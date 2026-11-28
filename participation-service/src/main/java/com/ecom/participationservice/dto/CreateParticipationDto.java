package com.ecom.participationservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CreateParticipationDto {

    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    @Positive(message = "L'identifiant de l'utilisateur doit être supérieur à 0")
    private Long userId;

    @NotNull(message = "L'identifiant de l'action est obligatoire")
    @Positive(message = "L'identifiant de l'action doit être supérieur à 0")
    private Long actionId;

    public CreateParticipationDto() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getActionId() {
        return actionId;
    }

    public void setActionId(Long actionId) {
        this.actionId = actionId;
    }
}