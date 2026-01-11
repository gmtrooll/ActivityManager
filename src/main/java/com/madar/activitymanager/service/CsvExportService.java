/**
 * Clasa serviciu pentru exportul activitatilor in format CSV
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.service;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CsvExportService {

    private final ActivityService activityService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @Autowired
    public CsvExportService(ActivityService activityService) {
        this.activityService = activityService;
    }

    /**
     * Genereaza continutul CSV pentru activitatile utilizatorului
     * 
     * @param user utilizatorul curent
     * @return continutul CSV ca String
     */
    public String generateCsv(User user) throws IOException {
        List<Activity> activities = activityService.findAllByUser(user);

        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);

        // Header CSV
        writer.println("ID,Titlu,Descriere,Status,Categorie,Data Start,Data Scadenta,Prioritate,Progres %");

        // Date
        for (Activity activity : activities) {
            writer.println(formatActivityToCsv(activity));
        }

        writer.flush();
        return stringWriter.toString();
    }

    /**
     * Formateaza o activitate ca linie CSV
     */
    private String formatActivityToCsv(Activity activity) {
        return String.format("%d,\"%s\",\"%s\",%s,%s,%s,%s,%d,%d",
                activity.getId(),
                escapeCsvField(activity.getTitle()),
                escapeCsvField(activity.getDescription()),
                activity.getStatus().getDisplayName(),
                activity.getCategory().getDisplayName(),
                activity.getStartDate() != null ? activity.getStartDate().format(DATE_FORMATTER) : "",
                activity.getDueDate() != null ? activity.getDueDate().format(DATE_FORMATTER) : "",
                activity.getPriority(),
                activity.getProgressPercentage());
    }

    /**
     * Escapeaza un camp pentru CSV (inlocuieste ghilimele duble)
     */
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        return field.replace("\"", "\"\"");
    }
}
