package com.ecom.participationservice.controller;

import com.ecom.participationservice.dto.CreateParticipationDto;
import com.ecom.participationservice.dto.ParticipationDto;
import com.ecom.participationservice.service.ParticipationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/participations")
@Validated
public class ParticipationController {

    private final ParticipationService participationService;

    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @PostMapping("/new")
    public ResponseEntity<ParticipationDto> createParticipation(
            @Valid @RequestBody CreateParticipationDto dto,
            @NotBlank @Size(max = 255)
            @RequestHeader("idempotencyKey") String idempotencyKey) {
        ParticipationDto created = participationService.createParticipation(dto, idempotencyKey);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ParticipationDto>> getAllParticipations() {
        List<ParticipationDto> participations = participationService.getAllParticipations();
        return new ResponseEntity<>(participations, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParticipationDto> getParticipationById(@PathVariable Long id) {
        ParticipationDto participation = participationService.getParticipationById(id);
        return new ResponseEntity<>(participation, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParticipationDto> updateParticipation(
            @PathVariable Long id,
            @Valid @RequestBody CreateParticipationDto dto) {
        ParticipationDto updated = participationService.updateParticipation(id, dto);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParticipation(@PathVariable Long id) {
        participationService.deleteParticipation(id);
        return ResponseEntity.noContent().build();
    }
}