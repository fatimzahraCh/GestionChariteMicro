package com.ecom.donservice.service;

import com.ecom.donservice.messaging.event.NotificationEmailRequestedEvent;
import java.time.Instant;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationEmailRequestedEvent> kafkaTemplate;
    private final String topicNotification;

    public NotificationProducer(
            KafkaTemplate<String, NotificationEmailRequestedEvent> kafkaTemplate,
            @Value("${app.kafka.topic.notification}") String topicNotification) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicNotification = topicNotification;
    }

    public void envoyer(Long donId, String correlationId, String email, String sujet, String contenu) {
        NotificationEmailRequestedEvent event = new NotificationEmailRequestedEvent(
                UUID.randomUUID(),
                1,
                Instant.now().toString(),
                correlationId,
                donId,
                email,
                sujet,
                contenu
        );

        String messageKey = String.valueOf(donId);

        kafkaTemplate.send(topicNotification, messageKey, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("[Kafka] Echec publication donId={} eventId={} : {}",
                                donId, event.eventId(), ex.getMessage());
                    } else {
                        log.info("[Kafka] Evenement publie donId={} partition={} offset={} eventId={}",
                                donId,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                event.eventId());
                    }
                });
    }
}