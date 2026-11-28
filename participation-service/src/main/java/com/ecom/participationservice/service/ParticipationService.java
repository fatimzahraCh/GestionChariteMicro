package com.ecom.participationservice.service;

import com.ecom.participationservice.dto.CreateParticipationDto;
import com.ecom.participationservice.dto.ParticipationDto;
import com.ecom.participationservice.entity.Participation;
import com.ecom.participationservice.entity.StatutParticipation;
import com.ecom.participationservice.exception.RessourceIntrouvableException;
import com.ecom.participationservice.feignClient.ActionDto;
import com.ecom.participationservice.feignClient.ResilientRequests;
import com.ecom.participationservice.feignClient.UserDto;
import com.ecom.participationservice.repository.ParticipationRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class ParticipationService {

    private final ParticipationRepository participationRepository;
    private final ResilientRequests resilientRequests;

    public ParticipationService(ParticipationRepository participationRepository, ResilientRequests resilientRequests) {
        this.participationRepository = participationRepository;
        this.resilientRequests = resilientRequests;
    }

    public ParticipationDto createParticipation(CreateParticipationDto dto, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("La clé d'idempotence est obligatoire");
        }

        Participation existing = participationRepository.findParticipationByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            return toDto(existing);
        }

        validateActiveUser(dto.getUserId());
        validateOpenAction(dto.getActionId());

        Participation participation = new Participation();
        participation.setUserId(dto.getUserId());
        participation.setActionId(dto.getActionId());
        participation.setDateParticipation(new Date());
        participation.setStatut(StatutParticipation.EN_ATTENTE);
        participation.setIdempotencyKey(idempotencyKey);

        Participation saved = participationRepository.save(participation);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public ParticipationDto getParticipationById(Long id) {
        return toDto(findParticipationOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ParticipationDto> getAllParticipations() {
        return participationRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ParticipationDto updateParticipation(Long id, CreateParticipationDto dto) {
        Participation existante = findParticipationOrThrow(id);

        if (dto.getUserId() != null) {
            validateActiveUser(dto.getUserId());
            existante.setUserId(dto.getUserId());
        }

        if (dto.getActionId() != null) {
            validateOpenAction(dto.getActionId());
            existante.setActionId(dto.getActionId());
        }

        Participation updated = participationRepository.save(existante);
        return toDto(updated);
    }

    public void deleteParticipation(Long id) {
        Participation existante = findParticipationOrThrow(id);
        participationRepository.delete(existante);
    }

    private Participation findParticipationOrThrow(Long id) {
        return participationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Participation non trouvée avec l'id : " + id));
    }

    private void validateActiveUser(Long userId) {
        UserDto user;
        try {
            user = resilientRequests.getUserByIdCreation(userId);
        } catch (FeignException.NotFound e) {
            throw new RessourceIntrouvableException("Utilisateur non trouvé avec l'id : " + userId);
        }
        if (!Integer.valueOf(1).equals(user.getEtat())) {
            throw new IllegalArgumentException("Utilisateur suspendu");
        }
    }

    private void validateOpenAction(Long actionId) {
        ActionDto action;
        try {
            action = resilientRequests.getActionByIdCreation(actionId);
        } catch (FeignException.NotFound e) {
            throw new RessourceIntrouvableException("Action non trouvée avec l'id : " + actionId);
        }
        if (!"OUVERTE".equals(action.getStatut())) {
            throw new IllegalArgumentException("Action clôturée");
        }
    }

    private ParticipationDto toDto(Participation entity) {
        return new ParticipationDto(
                entity.getId(),
                entity.getUserId(),
                entity.getActionId(),
                entity.getDateParticipation(),
                entity.getStatut()
        );
    }
}