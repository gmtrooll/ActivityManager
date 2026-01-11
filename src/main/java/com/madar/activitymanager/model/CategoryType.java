/**
 * Enumerare pentru categoriile de activitati
 * @author Madar Gabriel
 * @version 28 Decembrie 2025
 */
package com.madar.activitymanager.model;

public enum CategoryType {
    CURS("Curs"),
    LABORATOR("Laborator"),
    SEMINAR("Seminar"),
    PROIECT("Proiect"),
    EXAMEN("Examen"),
    STUDIU_INDIVIDUAL("Studiu Individual"),
    TIMP_LIBER("Timp Liber"),
    ALTCEVA("Altceva");

    private final String displayName;

    CategoryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
