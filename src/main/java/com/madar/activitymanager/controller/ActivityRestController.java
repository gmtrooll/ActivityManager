/**
 * REST Controller pentru API JSON (activitati)
 * Folosit pentru testare cu POSTMAN
 * @author Madar Gabriel
 * @version 10 Ianuarie 2026
 */
package com.madar.activitymanager.controller;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.User;
import com.madar.activitymanager.service.ActivityService;
import com.madar.activitymanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityRestController {

    private final ActivityService activityService;
    private final UserService userService;

    @Autowired
    public ActivityRestController(ActivityService activityService, UserService userService) {
        this.activityService = activityService;
        this.userService = userService;
    }

    /**
     * Endpoint lista activitati (JSON)
     * GET /api/activities
     */
    @GetMapping
    public ResponseEntity<List<Activity>> getAllActivities(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        User user = getCurrentUser(authentication);
        List<Activity> activities = activityService.findAllByUser(user);
        return ResponseEntity.ok(activities);
    }

    /**
     * Endpoint detaliu activitate
     * GET /api/activities/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Activity> getActivityById(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        User user = getCurrentUser(authentication);
        return activityService.findByIdAndUser(id, user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilizatorul nu a fost găsit"));
    }
}
