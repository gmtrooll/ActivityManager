/**
 * Enum pentru starile unei activitati
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.model;

public enum ActivityStatus {
    IN_PROGRESS("În desfășurare"),
    SUSPENDED("Suspendată"),
    FINISHED("Finalizată");

    private final String displayName;

    ActivityStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
