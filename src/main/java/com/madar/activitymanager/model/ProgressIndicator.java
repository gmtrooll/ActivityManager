/**
 * Clasa entitate pentru indicatorii de progres ai unei activitati
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "progress_indicators")
public class ProgressIndicator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Numele indicatorului este obligatoriu")
    @Size(min = 2, max = 200, message = "Numele trebuie să aibă între 2 și 200 caractere")
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Boolean completed = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    // Constructors
    public ProgressIndicator() {
    }

    public ProgressIndicator(String name) {
        this.name = name;
        this.completed = false;
    }

    public ProgressIndicator(String name, Boolean completed) {
        this.name = name;
        this.completed = completed;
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

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }
}
