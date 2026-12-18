package com.example.notification.messaging.event;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record NotificationEmailRequestedEvent(
        UUID eventId,
        int eventVersion,
        String occurredAt,
        String correlationId,
        Long donId,
        @NotBlank @Email String email,
        @NotBlank String sujet,
        @NotBlank String contenu
) {}