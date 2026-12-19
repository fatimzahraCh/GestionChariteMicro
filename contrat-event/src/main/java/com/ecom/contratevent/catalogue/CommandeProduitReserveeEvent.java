package com.ecom.contratevent.catalogue;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

public record CommandeProduitReserveeEvent(
        EnvelopeEvenement<CommandePayload> envelope
) {}
