/**
 * Controller pentru Dashboard - pagina principala dupa autentificare
 * @author Madar Gabriel
 * @version 05 Ianuarie 2026
 */
package com.madar.activitymanager.controller;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.User;
import com.madar.activitymanager.service.ActivityService;
import com.madar.activitymanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final ActivityService activityService;
    private final UserService userService;

    @Autowired
    public DashboardController(ActivityService activityService, UserService userService) {
        this.activityService = activityService;
        this.userService = userService;
    }

    /**
     * Pagina dashboard - Action Hub (Agenda, Upcoming, Urgent)
     */
    /**
     * Pagina principala - Hub Central
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model,
            @RequestParam(required = false, defaultValue = "time") String sort,
            @RequestParam(required = false, defaultValue = "time") String sortUpcoming,
            @RequestParam(required = false, defaultValue = "recent") String sortFinished) {
        User user = getCurrentUser(authentication);

        // 1. Agenda Zilei
        List<Activity> agenda = activityService.getTodayAgenda(user, sort);
        model.addAttribute("agenda", agenda);
        model.addAttribute("currentSort", sort);

        // 2. Activitati Viitoare
        List<Activity> upcoming = activityService.getUpcomingActivities(user, sortUpcoming);
        model.addAttribute("upcoming", upcoming);
        model.addAttribute("currentSortUpcoming", sortUpcoming);

        // 3. Istoric
        List<Activity> finished = activityService.getFinishedActivities(user, sortFinished);
        model.addAttribute("finished", finished);
        model.addAttribute("currentSortFinished", sortFinished);

        // User curent
        model.addAttribute("user", user);

        return "dashboard";
    }

    /**
     * Pagina statistici - Hub Analiza
     */
    @GetMapping("/statistics")
    public String statistics(Authentication authentication, Model model) {
        User user = getCurrentUser(authentication);

        // Statistici detaliate
        Map<String, Object> stats = activityService.getStatistics(user);
        model.addAttribute("stats", stats);
        model.addAttribute("user", user);

        return "statistics";
    }

    /**
     * Obtine utilizatorul curent din sesiune
     */
    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilizatorul nu a fost găsit"));
    }
}
