package com.ecom.contratevent.commun;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CommandePayload(
        @JsonProperty("commandeId") String commandeId,
        @JsonProperty("clientId") String clientId,
        @JsonProperty("montantTotal") BigDecimal montantTotal,
        @JsonProperty("dateCommande") Instant dateCommande,
        @JsonProperty("lignes") List<LigneCommandePayload> lignes
) {}
