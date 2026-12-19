package com.ecom.contratevent.commande;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

public record CommandeAnnuleeEvent(
        EnvelopeEvenement<CommandePayload> envelope,
        String motif
) {}
