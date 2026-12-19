package com.example.notification.messaging;

import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commande.CommandeConfirmeeEvent;
import com.example.notification.services.NotificationSagaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationSagaConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationSagaConsumer.class);

    private final NotificationSagaService notifications;
    private final ObjectMapper json;

    public NotificationSagaConsumer(NotificationSagaService notifications, ObjectMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-confirmee}")
    public void onCommandeConfirmee(String message) throws JsonProcessingException {
        CommandeConfirmeeEvent event = json.readValue(message, CommandeConfirmeeEvent.class);
        if (event == null || event.envelope() == null || event.envelope().payload() == null) {
            log.warn("CommandeConfirmeeEvent ignoré (envelope ou payload null) : {}", message);
            return;
        }
        notifications.confirmer(event.envelope().payload());
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-annulee}")
    public void onCommandeAnnulee(String message) throws JsonProcessingException {
        CommandeAnnuleeEvent event = json.readValue(message, CommandeAnnuleeEvent.class);
        if (event == null || event.envelope() == null || event.envelope().payload() == null) {
            log.warn("CommandeAnnuleeEvent ignoré (envelope ou payload null) : {}", message);
            return;
        }
        notifications.annuler(event.envelope().payload(), event.motif());
    }
}