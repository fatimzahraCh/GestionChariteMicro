package com.ecom.contratevent.commun;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record LigneCommandePayload(
        @JsonProperty("produitId") String produitId,
        @JsonProperty("quantite") int quantite,
        @JsonProperty("prixUnitaire") BigDecimal prixUnitaire
) {}
