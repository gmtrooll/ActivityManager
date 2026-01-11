/**
 * Entitate pentru categorii personalizate create de utilizator
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "custom_categories")
public class CustomCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Numele categoriei este obligatoriu")
    @Size(min = 2, max = 50, message = "Numele categoriei trebuie să aibă între 2 și 50 caractere")
    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 200)
    private String description;

    // Constructors
    public CustomCategory() {
    }

    public CustomCategory(String name) {
        this.name = name;
    }

    public CustomCategory(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returneaza display name pentru dropdown
     */
    public String getDisplayName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
