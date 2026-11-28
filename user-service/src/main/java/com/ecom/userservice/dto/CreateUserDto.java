package com.ecom.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserDto {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String name;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'adresse email n'est pas valide")
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
    private String email;

    @Min(value = 0, message = "L'état doit être 0 (suspendu) ou 1 (actif)")
    @Max(value = 1, message = "L'état doit être 0 (suspendu) ou 1 (actif)")
    private Integer etat;

    public CreateUserDto() {}

    public CreateUserDto(String name, String email, Integer etat) {
        this.name = name;
        this.email = email;
        this.etat = etat;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getEtat() { return etat; }
    public void setEtat(Integer etat) { this.etat = etat; }
}