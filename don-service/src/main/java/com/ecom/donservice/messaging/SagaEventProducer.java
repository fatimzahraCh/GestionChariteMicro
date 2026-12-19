package com.ecom.donservice.messaging;

import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commande.CommandeConfirmeeEvent;
import com.ecom.contratevent.commande.CommandeCreeeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Component
public class SagaEventProducer {
    private static final Logger log = LoggerFactory.getLogger(SagaEventProducer.class);

    private final KafkaTemplate<String, Object> kafka;
    private final String creee;
    private final String confirmee;
    private final String annulee;

    public SagaEventProducer(KafkaTemplate<String, Object> kafka,
                             @Value("${app.kafka.topic.commande-creee}") String creee,
                             @Value("${app.kafka.topic.commande-confirmee}") String confirmee,
                             @Value("${app.kafka.topic.commande-annulee}") String annulee) {
        this.kafka = kafka;
        this.creee = creee;
        this.confirmee = confirmee;
        this.annulee = annulee;
    }

    public void publierCommandeCreee(CommandePayload payload, String correlationId) {
        if (payload == null || payload.commandeId() == null) {
            log.warn("Publication CommandeCreee ignorée : payload ou commandeId null");
            return;
        }
        String id = UUID.randomUUID().toString();
        var envelope = new EnvelopeEvenement<>(id, 1, Instant.now(), correlationId, id, payload);
        envoyer(creee, payload.commandeId(), new CommandeCreeeEvent(envelope));
    }

    public void publierConfirmee(EnvelopeEvenement<CommandePayload> source) {
        if (!valide(source, "CommandeConfirmee")) return;
        var envelope = suite(source);
        envoyer(confirmee, source.payload().commandeId(), new CommandeConfirmeeEvent(envelope));
    }

    public void publierAnnulee(EnvelopeEvenement<CommandePayload> source, String motif) {
        if (!valide(source, "CommandeAnnulee")) return;
        var envelope = suite(source);
        envoyer(annulee, source.payload().commandeId(), new CommandeAnnuleeEvent(envelope, motif));
    }

    private boolean valide(EnvelopeEvenement<CommandePayload> source, String type) {
        if (source == null || source.payload() == null || source.payload().commandeId() == null) {
            log.warn("Publication {} ignorée : enveloppe ou payload incomplet", type);
            return false;
        }
        return true;
    }

    private void envoyer(String topic, String cle, Object event) {
        kafka.send(topic, cle, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Échec publication Kafka sur {} (clé={})", topic, cle, ex);
            } else if (result != null) {
                log.debug("Publié sur {} offset={}", topic, result.getRecordMetadata().offset());
            }
        });
    }

    private EnvelopeEvenement<CommandePayload> suite(EnvelopeEvenement<CommandePayload> source) {
        return new EnvelopeEvenement<>(
                UUID.randomUUID().toString(),
                1,
                Instant.now(),
                source.correlationId(),
                Objects.toString(source.eventId(), null),
                source.payload()
        );
    }
}