package com.ecom.donservice.controller;

import com.ecom.donservice.dto.CreateDonDto;
import com.ecom.donservice.dto.DonDto;
import com.ecom.donservice.dto.DonDtoFull;
import com.ecom.donservice.service.DonService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dons")
@Validated
public class DonController {

    private final DonService donService;

    public DonController(DonService donService) {
        this.donService = donService;
    }

    @PostMapping("/new")
    public ResponseEntity<DonDto> createDon(
            @Valid @RequestBody CreateDonDto dto,
            @NotBlank @Size(max = 255)
            @RequestHeader(name = "idempotencyKey") String idempotencyKey) {

        DonDto cree = donService.createDon(dto, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @GetMapping
    public ResponseEntity<List<DonDto>> getAllDons() {
        return ResponseEntity.ok(donService.getAllDons());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonDto> getDon(@PathVariable Long id) {
        return ResponseEntity.ok(donService.getDonById(id));
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<DonDtoFull> getDonDetail(@PathVariable Long id) {
        return ResponseEntity.ok(donService.getDonFullById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DonDto> updateDon(
            @PathVariable Long id,
            @Valid @RequestBody CreateDonDto dto) {
        return ResponseEntity.ok(donService.updateDon(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDon(@PathVariable Long id) {
        donService.deleteDon(id);
        return ResponseEntity.noContent().build();
    }
}