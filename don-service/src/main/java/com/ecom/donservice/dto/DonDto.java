package com.ecom.donservice.dto;

import com.ecom.donservice.entity.StatutDon;

import java.math.BigDecimal;
import java.util.Date;

public class DonDto {

    private Long id;
    private Long userId;
    private Long actionId;
    private BigDecimal montant;
    private Date dateDon;
    private StatutDon statut;

    public DonDto() {}

    public DonDto(Long id, Long userId, Long actionId, BigDecimal montant, Date dateDon, StatutDon statut) {
        this.id = id;
        this.userId = userId;
        this.actionId = actionId;
        this.montant = montant;
        this.dateDon = dateDon;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getActionId() { return actionId; }
    public void setActionId(Long actionId) { this.actionId = actionId; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public Date getDateDon() { return dateDon; }
    public void setDateDon(Date dateDon) { this.dateDon = dateDon; }

    public StatutDon getStatut() { return statut; }
    public void setStatut(StatutDon statut) { this.statut = statut; }
}