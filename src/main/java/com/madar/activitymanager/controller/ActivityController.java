/**
 * Controller pentru gestionarea activitatilor (CRUD complet)
 * Include sortare, filtrare, schimbare status si confirmare stergere
 * @author Madar Gabriel
 * @version 05 Ianuarie 2026
 */
package com.madar.activitymanager.controller;

import com.madar.activitymanager.model.*;
import com.madar.activitymanager.repository.CustomCategoryRepository;
import com.madar.activitymanager.service.ActivityService;
import com.madar.activitymanager.service.ProgressIndicatorService;
import com.madar.activitymanager.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final ProgressIndicatorService progressIndicatorService;
    private final UserService userService;
    private final CustomCategoryRepository customCategoryRepository;

    @Autowired
    public ActivityController(ActivityService activityService,
            ProgressIndicatorService progressIndicatorService,
            UserService userService,
            CustomCategoryRepository customCategoryRepository) {
        this.activityService = activityService;
        this.progressIndicatorService = progressIndicatorService;
        this.userService = userService;
        this.customCategoryRepository = customCategoryRepository;
    }

    /**
     * Lista activitatilor cu filtrare si sortare
     */
    @GetMapping
    public String listActivities(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) ActivityStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "dueDate") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);

        // Filtrare si sortare cu Java Streams
        List<Activity> activities = activityService.filterAndSort(
                user, category, status, search, sort, dir);

        model.addAttribute("activities", activities);
        model.addAttribute("categories", CategoryType.values());
        model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
        model.addAttribute("statuses", ActivityStatus.values());
        model.addAttribute("currentCategory", category);
        model.addAttribute("currentStatus", status);
        model.addAttribute("currentSearch", search);
        model.addAttribute("currentSort", sort);
        model.addAttribute("currentDir", dir);

        // Calcul timp executie (bonus)
        model.addAttribute("executionTime", activityService.getLastFilterExecutionTimeMs());

        return "activities/list";
    }

    /**
     * Formular pentru activitate noua
     */
    @GetMapping("/new")
    public String newActivityForm(Model model) {
        model.addAttribute("activity", new Activity());
        model.addAttribute("categories", CategoryType.values());
        model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
        model.addAttribute("isEdit", false);
        return "activities/form";
    }

    /**
     * Salvare activitate noua cu validare backend
     */
    @PostMapping
    public String saveActivity(@Valid @ModelAttribute("activity") Activity activity,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", CategoryType.values());
            model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
            model.addAttribute("isEdit", false);
            return "activities/form";
        }

        try {
            User user = getCurrentUser(authentication);
            activityService.save(activity, user);
            redirectAttributes.addFlashAttribute("success", "Activitate adăugată cu succes!");
            return "redirect:/activities";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", CategoryType.values());
            model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
            model.addAttribute("isEdit", false);
            return "activities/form";
        }
    }

    /**
     * Vizualizare detalii activitate
     */
    @GetMapping("/{id}")
    public String viewActivity(@PathVariable Long id,
            Authentication authentication,
            Model model) {
        User user = getCurrentUser(authentication);

        Activity activity = activityService.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        model.addAttribute("activity", activity);
        model.addAttribute("statuses", ActivityStatus.values());

        return "activities/detail";
    }

    /**
     * Formular editare activitate
     */
    @GetMapping("/{id}/edit")
    public String editActivityForm(@PathVariable Long id,
            Authentication authentication,
            Model model) {
        User user = getCurrentUser(authentication);

        Activity activity = activityService.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        model.addAttribute("activity", activity);
        model.addAttribute("categories", CategoryType.values());
        model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
        model.addAttribute("isEdit", true);

        return "activities/form";
    }

    /**
     * Actualizare activitate cu validare backend
     */
    @PostMapping("/{id}")
    public String updateActivity(@PathVariable Long id,
            @Valid @ModelAttribute("activity") Activity activity,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", CategoryType.values());
            model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
            model.addAttribute("isEdit", true);
            return "activities/form";
        }

        try {
            User user = getCurrentUser(authentication);
            activityService.update(id, activity, user);
            redirectAttributes.addFlashAttribute("success", "Activitate actualizată cu succes!");
            return "redirect:/activities/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", CategoryType.values());
            model.addAttribute("customCategories", customCategoryRepository.findAllByOrderByNameAsc());
            model.addAttribute("isEdit", true);
            return "activities/form";
        }
    }

    /**
     * Creare categorie custom noua
     */
    @PostMapping("/categories/custom")
    public String addCustomCategory(@RequestParam String categoryName,
            @RequestHeader(value = "Referer", required = false) String referer,
            RedirectAttributes redirectAttributes) {
        try {
            if (categoryName == null || categoryName.trim().length() < 2) {
                redirectAttributes.addFlashAttribute("error",
                        "Numele categoriei trebuie să aibă cel puțin 2 caractere");
            } else {
                String trimmedName = categoryName.trim();
                // Verificam prefixul pentru a evita confuzii
                if (trimmedName.toUpperCase().startsWith("CUSTOM:")) {
                    trimmedName = trimmedName.substring(7);
                }

                if (!customCategoryRepository.existsByName(trimmedName)) {
                    CustomCategory newCategory = new CustomCategory(trimmedName);
                    customCategoryRepository.save(newCategory);
                    redirectAttributes.addFlashAttribute("success", "Categorie '" + trimmedName + "' a fost creată!");
                } else {
                    redirectAttributes.addFlashAttribute("error", "Categoria '" + trimmedName + "' există deja!");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Eroare la crearea categoriei: " + e.getMessage());
        }
        return "redirect:" + (referer != null ? referer : "/activities/new");
    }

    /**
     * Stergere categorie custom
     */
    @PostMapping("/categories/custom/{id}/delete")
    public String deleteCustomCategory(@PathVariable Long id,
            @RequestHeader(value = "Referer", required = false) String referer,
            RedirectAttributes redirectAttributes) {
        try {
            customCategoryRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Categorie ștearsă cu succes!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Eroare la ștergerea categoriei: " + e.getMessage());
        }
        return "redirect:" + (referer != null ? referer : "/activities/new");
    }

    /**
     * Pagina de confirmare stergere (Step 1 din 2-step delete)
     */
    @GetMapping("/{id}/confirm-delete")
    public String confirmDelete(@PathVariable Long id,
            Authentication authentication,
            Model model) {
        User user = getCurrentUser(authentication);

        Activity activity = activityService.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        model.addAttribute("activity", activity);

        return "activities/confirm-delete";
    }

    /**
     * Stergere activitate (Step 2 - dupa confirmare)
     */
    @PostMapping("/{id}/delete")
    public String deleteActivity(@PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            User user = getCurrentUser(authentication);
            activityService.delete(id, user);
            redirectAttributes.addFlashAttribute("success", "Activitate ștearsă cu succes!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/activities";
    }

    /**
     * Schimbare status activitate
     */
    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
            @RequestParam ActivityStatus status,
            @RequestParam(required = false) String source,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            User user = getCurrentUser(authentication);
            activityService.changeStatus(id, status, user);
            redirectAttributes.addFlashAttribute("success", "Status actualizat!");

            if ("dashboard".equals(source)) {
                return "redirect:/dashboard";
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/activities/" + id;
    }

    /**
     * Adaugare indicator de progres
     */
    @PostMapping("/{id}/indicators")
    public String addIndicator(@PathVariable Long id,
            @RequestParam String name,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            User user = getCurrentUser(authentication);
            progressIndicatorService.addIndicator(id, name, user);
            redirectAttributes.addFlashAttribute("success", "Indicator adăugat!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/activities/" + id;
    }

    /**
     * Toggle completare indicator
     */
    @PostMapping("/indicators/{indicatorId}/toggle")
    public String toggleIndicator(@PathVariable Long indicatorId,
            @RequestParam Long activityId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            User user = getCurrentUser(authentication);
            progressIndicatorService.toggleCompleted(indicatorId, user);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/activities/" + activityId;
    }

    /**
     * Stergere indicator
     */
    @PostMapping("/indicators/{indicatorId}/delete")
    public String deleteIndicator(@PathVariable Long indicatorId,
            @RequestParam Long activityId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            User user = getCurrentUser(authentication);
            progressIndicatorService.delete(indicatorId, user);
            redirectAttributes.addFlashAttribute("success", "Indicator șters!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/activities/" + activityId;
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
