package com.ecom.participationservice.dto;

import com.ecom.participationservice.entity.StatutParticipation;

import java.util.Date;

public class ParticipationDto {

    private Long id;
    private Long userId;
    private Long actionId;
    private Date dateParticipation;
    private StatutParticipation statut;

    public ParticipationDto() {
    }

    public ParticipationDto(Long id, Long userId, Long actionId, Date dateParticipation, StatutParticipation statut) {
        this.id = id;
        this.userId = userId;
        this.actionId = actionId;
        this.dateParticipation = dateParticipation;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getActionId() { return actionId; }
    public void setActionId(Long actionId) { this.actionId = actionId; }

    public Date getDateParticipation() { return dateParticipation; }
    public void setDateParticipation(Date dateParticipation) { this.dateParticipation = dateParticipation; }

    public StatutParticipation getStatut() { return statut; }
    public void setStatut(StatutParticipation statut) { this.statut = statut; }
}