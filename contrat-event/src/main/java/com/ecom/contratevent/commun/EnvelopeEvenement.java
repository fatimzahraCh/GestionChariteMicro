package com.ecom.contratevent.commun;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record EnvelopeEvenement<T>(
        @JsonProperty("eventId") String eventId,
        @JsonProperty("eventVersion") int eventVersion,
        @JsonProperty("occurredAt") Instant occurredAt,
        @JsonProperty("correlationId") String correlationId,
        @JsonProperty("causationId") String causationId,
        @JsonProperty("payload") T payload
) {}
