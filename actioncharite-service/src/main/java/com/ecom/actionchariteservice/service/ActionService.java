package com.ecom.actionchariteservice.service;

import com.ecom.actionchariteservice.dto.ActionDto;
import com.ecom.actionchariteservice.dto.CreateActionDto;
import com.ecom.actionchariteservice.entity.ActionCharite;
import com.ecom.actionchariteservice.repository.ActionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ActionService {

    private final ActionRepository actionRepository;

    public ActionService(ActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    public ActionDto createAction(CreateActionDto dto) {
        ActionCharite entity = new ActionCharite();
        entity.setTitre(dto.getTitre().trim());
        entity.setDescription(dto.getDescription());
        entity.setStatut(dto.getStatut().trim());

        ActionCharite saved = actionRepository.save(entity);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ActionDto> getAllActions() {
        return actionRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ActionDto getActionById(Long id) {
        ActionCharite entity = findActionOrThrow(id);
        return toDto(entity);
    }

    public ActionDto updateAction(Long id, CreateActionDto dto) {
        ActionCharite entity = findActionOrThrow(id);
        entity.setTitre(dto.getTitre().trim());
        entity.setDescription(dto.getDescription());
        entity.setStatut(dto.getStatut().trim());

        ActionCharite updated = actionRepository.save(entity);
        return toDto(updated);
    }

    public void deleteAction(Long id) {
        ActionCharite entity = findActionOrThrow(id);
        actionRepository.delete(entity);
    }

    private ActionCharite findActionOrThrow(Long id) {
        return actionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Action charité introuvable avec l'id : " + id
                ));
    }

    private ActionDto toDto(ActionCharite entity) {
        return new ActionDto(
                entity.getId(),
                entity.getTitre(),
                entity.getDescription(),
                entity.getStatut()
        );
    }
}