package com.ecom.organisationservice.dto;

public class OrganisationDto {

    private Long id;
    private String nom;
    private String description;
    private String email;
    private String telephone;
    private String adresse;

    public OrganisationDto() {
    }

    public OrganisationDto(Long id, String nom, String description, String email, String telephone, String adresse) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.email = email;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }
}