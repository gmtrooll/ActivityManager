/**
 * Controller pentru exportul activitatilor in format CSV
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.controller;

import com.madar.activitymanager.model.User;
import com.madar.activitymanager.service.CsvExportService;
import com.madar.activitymanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
public class ExportController {

    private final CsvExportService csvExportService;
    private final UserService userService;

    @Autowired
    public ExportController(CsvExportService csvExportService, UserService userService) {
        this.csvExportService = csvExportService;
        this.userService = userService;
    }

    /**
     * Export activitati in format CSV
     */
    @GetMapping("/activities/export")
    public ResponseEntity<byte[]> exportToCsv(Authentication authentication) throws IOException {
        User user = getCurrentUser(authentication);

        String csvContent = csvExportService.generateCsv(user);
        byte[] csvBytes = csvContent.getBytes("UTF-8");

        String filename = "activitati_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }

    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilizatorul nu a fost găsit"));
    }
}
