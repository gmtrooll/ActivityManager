/**
 * Entitate pentru activitati
 * @author Madar Gabriel
 * @version 28 Decembrie 2025
 */
package com.madar.activitymanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Titlul este obligatoriu")
    @Size(min = 3, max = 200, message = "Titlul trebuie să aibă între 3 și 200 caractere")
    @Column(nullable = false)
    private String title;

    @Size(max = 1000, message = "Descrierea poate avea maxim 1000 caractere")
    @Column(length = 1000)
    private String description;

    @NotNull(message = "Statusul este obligatoriu")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityStatus status = ActivityStatus.IN_PROGRESS;

    // Categorie optionala (daca e setata una custom)
    @Enumerated(EnumType.STRING)
    private CategoryType category;

    // Categorie personalizata
    @Column(name = "custom_category_name")
    private String customCategoryName;

    @NotNull(message = "Data de start este obligatorie")
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @NotNull(message = "Data scadentă este obligatorie")
    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @Min(value = 1, message = "Prioritatea minimă este 1")
    @Max(value = 5, message = "Prioritatea maximă este 5")
    @Column(nullable = false)
    private Integer priority = 3;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProgressIndicator> progressIndicators = new ArrayList<>();

    // Constructori
    public Activity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getteri si Setteri
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public CategoryType getCategory() {
        return category;
    }

    public void setCategory(CategoryType category) {
        this.category = category;
    }

    public String getCustomCategoryName() {
        return customCategoryName;
    }

    public void setCustomCategoryName(String customCategoryName) {
        this.customCategoryName = customCategoryName;
    }

    /**
     * Numele categoriei pentru afisare
     */
    public String getCategoryDisplayName() {
        if (category != null) {
            return category.getDisplayName();
        } else if (customCategoryName != null && !customCategoryName.isEmpty()) {
            return customCategoryName;
        }
        return "Necategorizat";
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<ProgressIndicator> getProgressIndicators() {
        return progressIndicators;
    }

    public void setProgressIndicators(List<ProgressIndicator> progressIndicators) {
        this.progressIndicators = progressIndicators;
    }

    // Metode ajutatoare
    public void addProgressIndicator(ProgressIndicator indicator) {
        progressIndicators.add(indicator);
        indicator.setActivity(this);
    }

    public void removeProgressIndicator(ProgressIndicator indicator) {
        progressIndicators.remove(indicator);
        indicator.setActivity(null);
    }

    /**
     * Calculeaza procentul de completare
     * 
     * @return procent (0-100)
     */
    public int getProgressPercentage() {
        if (progressIndicators.isEmpty()) {
            return status == ActivityStatus.FINISHED ? 100 : 0;
        }
        long completed = progressIndicators.stream()
                .filter(ProgressIndicator::getCompleted)
                .count();
        return (int) ((completed * 100) / progressIndicators.size());
    }

    /**
     * Verifica daca activitatea e urgenta
     * 
     * @return true daca e urgenta
     */
    public boolean isUrgent() {
        if (status == ActivityStatus.FINISHED) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        // Urgent doar daca a inceput si scade rapid (< 24h)
        if (startDate != null && startDate.isAfter(now)) {
            return false; // Nu a inceput inca
        }

        LocalDateTime oneDayFromNow = now.plusDays(1);
        return dueDate != null && dueDate.isBefore(oneDayFromNow);
    }

    /**
     * Verifica daca activitatea e depasita
     * 
     * @return true daca e depasita
     */
    public boolean isOverdue() {
        if (status == ActivityStatus.FINISHED) {
            return false;
        }
        return dueDate != null && dueDate.isBefore(LocalDateTime.now());
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
