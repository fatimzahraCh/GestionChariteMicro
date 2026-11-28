package com.ecom.organisationservice.service;

import com.ecom.organisationservice.dto.CreateOrganisationDto;
import com.ecom.organisationservice.dto.OrganisationDto;
import com.ecom.organisationservice.entity.Organisation;
import com.ecom.organisationservice.exception.RessourceIntrouvableException;
import com.ecom.organisationservice.repository.OrganisationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrganisationService {

    private final OrganisationRepository organisationRepository;

    public OrganisationService(OrganisationRepository organisationRepository) {
        this.organisationRepository = organisationRepository;
    }

    public OrganisationDto createOrganisation(CreateOrganisationDto dto) {
        Organisation organisation = new Organisation();
        organisation.setNom(dto.getNom().trim());
        organisation.setDescription(dto.getDescription());
        organisation.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        organisation.setTelephone(dto.getTelephone());
        organisation.setAdresse(dto.getAdresse());

        Organisation saved = organisationRepository.save(organisation);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganisationDto> getAllOrganisations() {
        return organisationRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganisationDto getOrganisationById(Long id) {
        return toDto(findOrganisationOrThrow(id));
    }

    public OrganisationDto updateOrganisation(Long id, CreateOrganisationDto dto) {
        Organisation organisation = findOrganisationOrThrow(id);
        organisation.setNom(dto.getNom().trim());
        organisation.setDescription(dto.getDescription());
        organisation.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        organisation.setTelephone(dto.getTelephone());
        organisation.setAdresse(dto.getAdresse());

        Organisation updated = organisationRepository.save(organisation);
        return toDto(updated);
    }

    public void deleteOrganisation(Long id) {
        Organisation organisation = findOrganisationOrThrow(id);
        organisationRepository.delete(organisation);
    }

    private Organisation findOrganisationOrThrow(Long id) {
        return organisationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Organisation non trouvée avec l'id : " + id));
    }

    private OrganisationDto toDto(Organisation entity) {
        return new OrganisationDto(
                entity.getId(),
                entity.getNom(),
                entity.getDescription(),
                entity.getEmail(),
                entity.getTelephone(),
                entity.getAdresse()
        );
    }
}