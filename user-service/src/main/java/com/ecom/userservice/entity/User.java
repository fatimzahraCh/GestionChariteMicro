package com.ecom.userservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150, unique = true)
    private String email;

    // 1 = actif, 0 = suspendu
    @Column(nullable = false)
    private Integer etat = 1;

    public User() {}

    public User(Long id, String name, String email, Integer etat) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.etat = etat;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getEtat() { return etat; }
    public void setEtat(Integer etat) { this.etat = etat; }
}