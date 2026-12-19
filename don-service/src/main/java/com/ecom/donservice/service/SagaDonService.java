package com.ecom.donservice.service;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;
import com.ecom.donservice.entity.Don;
import com.ecom.donservice.entity.StatutDon;
import com.ecom.donservice.messaging.SagaEventProducer;
import com.ecom.donservice.repository.DonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class SagaDonService {
    private static final Logger log = LoggerFactory.getLogger(SagaDonService.class);

    private final DonRepository dons;
    private final SagaEventProducer producer;

    public SagaDonService(DonRepository dons, SagaEventProducer producer) {
        this.dons = dons;
        this.producer = producer;
    }

    @Transactional
    public void validerEtape(EnvelopeEvenement<CommandePayload> event, boolean client) {
        Don don = verrouiller(event);
        if (don == null || don.getStatut() != StatutDon.EN_ATTENTE) return;
        if (client) don.setClientValide(true);
        else don.setProduitReserve(true);
        if (don.isClientValide() && don.isProduitReserve()) {
            don.setStatut(StatutDon.VALIDE);
            apresCommit(() -> producer.publierConfirmee(event));
        }
    }

    @Transactional
    public void annuler(EnvelopeEvenement<CommandePayload> event, String motif) {
        Don don = verrouiller(event);
        if (don == null || don.getStatut() != StatutDon.EN_ATTENTE) return;
        don.setStatut(StatutDon.ANNULE);
        apresCommit(() -> producer.publierAnnulee(event, motif));
    }

    @Transactional
    public void appliquerStatutFinal(EnvelopeEvenement<CommandePayload> event, boolean annule) {
        Don don = verrouiller(event);
        if (don != null && don.getStatut() == StatutDon.EN_ATTENTE) {
            don.setStatut(annule ? StatutDon.ANNULE : StatutDon.VALIDE);
        }
    }

    private Don verrouiller(EnvelopeEvenement<CommandePayload> event) {
        if (event == null || event.payload() == null || event.payload().commandeId() == null) {
            log.warn("Événement Saga incomplet ou nul ignoré : {}", event);
            return null;
        }
        Long id = Long.valueOf(event.payload().commandeId());
        return dons.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("Don introuvable : " + id));
    }

    private void apresCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }
}