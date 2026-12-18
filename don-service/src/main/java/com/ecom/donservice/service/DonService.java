package com.ecom.donservice.service;

import com.ecom.donservice.dto.CreateDonDto;
import com.ecom.donservice.dto.DonDto;
import com.ecom.donservice.dto.DonDtoFull;
import com.ecom.donservice.entity.Don;
import com.ecom.donservice.entity.StatutDon;
import com.ecom.donservice.exception.RessourceIntrouvableException;
import com.ecom.donservice.feignClient.ActionDto;
import com.ecom.donservice.feignClient.ResilientRequests;
import com.ecom.donservice.feignClient.UserDto;
import com.ecom.donservice.repository.DonRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class DonService {

    private final DonRepository donRepository;
    private final ResilientRequests resilientRequests;
    private final NotificationProducer notificationProducer;

    public DonService(DonRepository donRepository,
                      ResilientRequests resilientRequests,
                      NotificationProducer notificationProducer) {
        this.donRepository = donRepository;
        this.resilientRequests = resilientRequests;
        this.notificationProducer = notificationProducer;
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

        UserDto user = resilientRequests.getUserByIdCreation(dto.getUserId());
        if (!Integer.valueOf(1).equals(user.getEtat())) {
            throw new IllegalArgumentException("Utilisateur suspendu");
        }

        ActionDto action = resilientRequests.getActionByIdCreation(dto.getActionId());
        if (!"OUVERTE".equals(action.getStatut())) {
            throw new IllegalArgumentException("Action clôturée");
        }

        Don don = new Don();
        don.setUserId(dto.getUserId());
        don.setActionId(dto.getActionId());
        don.setMontant(dto.getMontant());
        don.setDateDon(new Date());
        don.setStatut(StatutDon.EN_ATTENTE);
        don.setIdempotencyKey(idempotencyKey);

        Don savedDon = donRepository.save(don);

        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            Long donId = savedDon.getId();
            String correlationId = UUID.randomUUID().toString();
            String email = user.getEmail();
            String sujet = "Confirmation de votre don #" + donId;
            String contenu = "Bonjour " + user.getName()
                    + ", votre don d'un montant de " + savedDon.getMontant()
                    + " pour l'action \"" + action.getTitre()
                    + "\" a bien été enregistré.";

            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        notificationProducer.envoyer(donId, correlationId, email, sujet, contenu);
                    }
                });
            } else {
                notificationProducer.envoyer(donId, correlationId, email, sujet, contenu);
            }
        }

        return toDto(savedDon);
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
            UserDto user = resilientRequests.getUserByIdCreation(dto.getUserId());
            if (!Integer.valueOf(1).equals(user.getEtat())) {
                throw new IllegalArgumentException("Utilisateur suspendu");
            }
            existant.setUserId(dto.getUserId());
        }

        if (dto.getActionId() != null) {
            ActionDto action = resilientRequests.getActionByIdCreation(dto.getActionId());
            if (!"OUVERTE".equals(action.getStatut())) {
                throw new IllegalArgumentException("Action clôturée");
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