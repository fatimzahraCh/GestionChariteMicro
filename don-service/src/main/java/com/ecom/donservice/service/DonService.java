package com.ecom.donservice.service;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.LigneCommandePayload;
import com.ecom.donservice.dto.CreateDonDto;
import com.ecom.donservice.dto.DonDto;
import com.ecom.donservice.dto.DonDtoFull;
import com.ecom.donservice.entity.Don;
import com.ecom.donservice.entity.StatutDon;
import com.ecom.donservice.exception.RessourceIntrouvableException;
import com.ecom.donservice.feignClient.ActionDto;
import com.ecom.donservice.feignClient.ResilientRequests;
import com.ecom.donservice.feignClient.UserDto;
import com.ecom.donservice.messaging.SagaEventProducer;
import com.ecom.donservice.repository.DonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class DonService {

    private static final Logger log = LoggerFactory.getLogger(DonService.class);

    private final DonRepository donRepository;
    private final ResilientRequests resilientRequests;
    private final SagaEventProducer sagaEventProducer;

    @Value("${app.remote-check.enabled:true}")
    private boolean remoteCheckEnabled;

    public DonService(DonRepository donRepository,
                      ResilientRequests resilientRequests,
                      SagaEventProducer sagaEventProducer) {
        this.donRepository = donRepository;
        this.resilientRequests = resilientRequests;
        this.sagaEventProducer = sagaEventProducer;
    }

    public DonDto createDon(CreateDonDto dto, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 255) {
            throw new IllegalArgumentException("Clé d'idempotence invalide");
        }

        Optional<Don> donExistant = donRepository.findDonByIdempotencyKey(idempotencyKey);
        if (donExistant.isPresent()) {
            return toDto(donExistant.get());
        }

        UserDto user;
        ActionDto action;

        if (remoteCheckEnabled) {
            user = resilientRequests.getUserByIdCreation(dto.getUserId());
            if (!Integer.valueOf(1).equals(user.getEtat())) {
                throw new IllegalArgumentException("Utilisateur suspendu");
            }

            action = resilientRequests.getActionByIdCreation(dto.getActionId());
            if (!"OUVERTE".equals(action.getStatut())) {
                throw new IllegalArgumentException("Action clôturée");
            }
        } else {
            log.warn("Bypass vérification distante activé en local pour userId={}, actionId={}",
                    dto.getUserId(), dto.getActionId());
            user = new UserDto();
            user.setId(dto.getUserId());
            user.setEtat(1);

            action = new ActionDto();
            action.setId(dto.getActionId());
            action.setStatut("OUVERTE");
        }

        Don don = new Don();
        don.setUserId(dto.getUserId());
        don.setActionId(dto.getActionId());
        don.setMontant(dto.getMontant());
        don.setDateDon(new Date());
        don.setStatut(StatutDon.EN_ATTENTE);
        don.setIdempotencyKey(idempotencyKey);

        Don savedDon = donRepository.save(don);

        Long donId = savedDon.getId();
        String correlationId = UUID.randomUUID().toString();
        BigDecimal montant = savedDon.getMontant() != null
                ? BigDecimal.valueOf(savedDon.getMontant().doubleValue())
                : BigDecimal.ZERO;

        List<LigneCommandePayload> lignes = List.of(
                new LigneCommandePayload(
                        String.valueOf(action.getId()),
                        1,
                        montant
                )
        );

        Instant dateCommande = savedDon.getDateDon() != null
                ? savedDon.getDateDon().toInstant()
                : Instant.now();

        CommandePayload payload = new CommandePayload(
                String.valueOf(donId),
                String.valueOf(user.getId()),
                montant,
                dateCommande,
                lignes
        );

        publierApresCommit(payload, correlationId);

        return toDto(savedDon);
    }

    private void publierApresCommit(CommandePayload payload, String correlationId) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sagaEventProducer.publierCommandeCreee(payload, correlationId);
                }
            });
        } else {
            sagaEventProducer.publierCommandeCreee(payload, correlationId);
        }
    }

    @Transactional(readOnly = true)
    public List<DonDto> getAllDons() {
        return donRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "dons", key = "#id")
    public DonDto getDonById(Long id) {
        return toDto(findDonOrThrow(id));
    }

    @CacheEvict(value = {"dons", "donsFull"}, key = "#id")
    public DonDto updateDon(Long id, CreateDonDto dto) {
        Don existant = findDonOrThrow(id);

        if (dto.getUserId() != null) {
            if (remoteCheckEnabled) {
                UserDto user = resilientRequests.getUserByIdCreation(dto.getUserId());
                if (!Integer.valueOf(1).equals(user.getEtat())) {
                    throw new IllegalArgumentException("Utilisateur suspendu");
                }
            }
            existant.setUserId(dto.getUserId());
        }

        if (dto.getActionId() != null) {
            if (remoteCheckEnabled) {
                ActionDto action = resilientRequests.getActionByIdCreation(dto.getActionId());
                if (!"OUVERTE".equals(action.getStatut())) {
                    throw new IllegalArgumentException("Action clôturée");
                }
            }
            existant.setActionId(dto.getActionId());
        }

        if (dto.getMontant() != null) {
            existant.setMontant(dto.getMontant());
        }

        Don updated = donRepository.save(existant);
        return toDto(updated);
    }

    @CacheEvict(value = {"dons", "donsFull"}, key = "#id")
    public void deleteDon(Long id) {
        Don existant = findDonOrThrow(id);
        donRepository.delete(existant);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "donsFull", key = "#id")
    public DonDtoFull getDonFullById(Long id) {
        Don don = findDonOrThrow(id);

        DonDtoFull dto = new DonDtoFull();
        dto.setId(don.getId());
        dto.setUserId(don.getUserId());
        dto.setActionId(don.getActionId());
        dto.setMontant(don.getMontant());
        dto.setDateDon(don.getDateDon());
        dto.setStatut(don.getStatut());
        dto.setIdempotencyKey(don.getIdempotencyKey());

        if (remoteCheckEnabled) {
            UserDto user = resilientRequests.getUserByIdLecture(don.getUserId());
            if (user != null) {
                dto.setUserName(user.getName());
                dto.setUserEmail(user.getEmail());
            }

            ActionDto action = resilientRequests.getActionByIdLecture(don.getActionId());
            if (action != null) {
                dto.setActionTitre(action.getTitre());
                dto.setActionStatut(action.getStatut());
            }
        }

        return dto;
    }

    private Don findDonOrThrow(Long id) {
        return donRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Don introuvable"));
    }

    private DonDto toDto(Don entity) {
        return new DonDto(
                entity.getId(),
                entity.getUserId(),
                entity.getActionId(),
                entity.getMontant(),
                entity.getDateDon(),
                entity.getStatut()
        );
    }
}