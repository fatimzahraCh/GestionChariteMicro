package com.ecom.actionchariteservice.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateActionDto {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private String description;

    @NotBlank(message = "Le statut est obligatoire")
    private String statut; // OUVERTE ou CLOTUREE

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}