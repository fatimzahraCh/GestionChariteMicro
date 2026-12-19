package com.ecom.contratevent.client;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

public record CommandeClientValideeEvent(
        EnvelopeEvenement<CommandePayload> envelope
) {}
