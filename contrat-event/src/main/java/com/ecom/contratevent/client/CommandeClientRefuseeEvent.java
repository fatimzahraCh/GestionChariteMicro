package com.ecom.contratevent.client;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

public record CommandeClientRefuseeEvent(
        EnvelopeEvenement<CommandePayload> envelope,
        String motif
) {}
