package com.ecom.donservice.messaging;

import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commande.CommandeConfirmeeEvent;
import com.ecom.donservice.service.SagaDonService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SagaReplyConsumer {
    private static final Logger log = LoggerFactory.getLogger(SagaReplyConsumer.class);

    private final SagaDonService sagaDonService;
    private final ObjectMapper json;

    public SagaReplyConsumer(SagaDonService sagaDonService, ObjectMapper json) {
        this.sagaDonService = sagaDonService;
        this.json = json;
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-confirmee}")
    public void onCommandeConfirmee(String message) throws JsonProcessingException {
        CommandeConfirmeeEvent event = json.readValue(message, CommandeConfirmeeEvent.class);
        if (event == null || event.envelope() == null || event.envelope().payload() == null) {
            log.warn("CommandeConfirmeeEvent ignoré (enveloppe ou payload null) : {}", message);
            return;
        }
        sagaDonService.appliquerStatutFinal(event.envelope(), false);
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-annulee}")
    public void onCommandeAnnulee(String message) throws JsonProcessingException {
        CommandeAnnuleeEvent event = json.readValue(message, CommandeAnnuleeEvent.class);
        if (event == null || event.envelope() == null || event.envelope().payload() == null) {
            log.warn("CommandeAnnuleeEvent ignoré (enveloppe ou payload null) : {}", message);
            return;
        }
        sagaDonService.appliquerStatutFinal(event.envelope(), true);
    }
}