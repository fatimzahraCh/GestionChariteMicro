package com.ecom.contratevent.commande;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

public record CommandeCreeeEvent(
        EnvelopeEvenement<CommandePayload> envelope
) {}
