package com.ecom.actionchariteservice.controller;

import com.ecom.actionchariteservice.dto.ActionDto;
import com.ecom.actionchariteservice.dto.CreateActionDto;
import com.ecom.actionchariteservice.service.ActionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/actions")
@Validated
public class ActionController {

    private final ActionService actionService;

    public ActionController(ActionService actionService) {
        this.actionService = actionService;
    }

    @PostMapping("/new")
    public ResponseEntity<ActionDto> createAction(@Valid @RequestBody CreateActionDto dto) {
        ActionDto created = actionService.createAction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ActionDto>> getAllActions() {
        return ResponseEntity.ok(actionService.getAllActions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActionDto> getActionById(@PathVariable Long id) {
        return ResponseEntity.ok(actionService.getActionById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActionDto> updateAction(
            @PathVariable Long id,
            @Valid @RequestBody CreateActionDto dto) {
        return ResponseEntity.ok(actionService.updateAction(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAction(@PathVariable Long id) {
        actionService.deleteAction(id);
        return ResponseEntity.noContent().build();
    }
}