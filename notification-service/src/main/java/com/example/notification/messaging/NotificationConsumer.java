package com.example.notification.messaging;

import com.example.notification.dto.NotificationEmailDto;
import com.example.notification.messaging.event.NotificationEmailRequestedEvent;
import com.example.notification.services.NotificationService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final Validator validator;

    @KafkaListener(topics = "${app.kafka.topic.notification}")
    public void receive(
            @Payload NotificationEmailRequestedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("[Kafka] Message received eventId={} donId={} partition={} offset={}",
                event.eventId(), event.donId(), partition, offset);

        NotificationEmailDto dto = new NotificationEmailDto(
                event.email(),
                event.sujet(),
                event.contenu()
        );

        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException("Invalid event eventId=" + event.eventId(), violations);
        }

        notificationService.envoyerEmail(dto);
        log.info("[Kafka] Email sent eventId={} recipient={}", event.eventId(), event.email());
    }
}