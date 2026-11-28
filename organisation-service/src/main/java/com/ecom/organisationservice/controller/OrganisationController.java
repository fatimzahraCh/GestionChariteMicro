package com.ecom.organisationservice.controller;

import com.ecom.organisationservice.dto.CreateOrganisationDto;
import com.ecom.organisationservice.dto.OrganisationDto;
import com.ecom.organisationservice.service.OrganisationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organisations")
public class OrganisationController {

    private final OrganisationService organisationService;

    public OrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    @PostMapping("/new")
    public ResponseEntity<OrganisationDto> createOrganisation(@Valid @RequestBody CreateOrganisationDto dto) {
        OrganisationDto created = organisationService.createOrganisation(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrganisationDto>> getAllOrganisations() {
        List<OrganisationDto> organisations = organisationService.getAllOrganisations();
        return new ResponseEntity<>(organisations, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganisationDto> getOrganisationById(@PathVariable Long id) {
        OrganisationDto organisation = organisationService.getOrganisationById(id);
        return new ResponseEntity<>(organisation, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganisationDto> updateOrganisation(
            @PathVariable Long id,
            @Valid @RequestBody CreateOrganisationDto dto) {
        OrganisationDto updated = organisationService.updateOrganisation(id, dto);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrganisation(@PathVariable Long id) {
        organisationService.deleteOrganisation(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}