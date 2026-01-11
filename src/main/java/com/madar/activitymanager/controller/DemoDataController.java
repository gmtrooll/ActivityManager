package com.madar.activitymanager.controller;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.ActivityStatus;
import com.madar.activitymanager.model.CategoryType;
import com.madar.activitymanager.model.User;
import com.madar.activitymanager.repository.ActivityRepository;
import com.madar.activitymanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Controller
@RequestMapping("/demo")
public class DemoDataController {

    private final ActivityRepository activityRepository;
    private final UserService userService;
    private final Random random = new Random();

    @Autowired
    public DemoDataController(ActivityRepository activityRepository, UserService userService) {
        this.activityRepository = activityRepository;
        this.userService = userService;
    }

    @GetMapping("/generate")
    public String generateDemoData(Authentication authentication, RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Utilizatorul nu a fost găsit"));

        List<Activity> activities = new ArrayList<>();
        int count = 50;

        String[] cursuri = { "Programare Java", "Sisteme de Operare", "Baze de Date", "Inteligență Artificială",
                "Structuri de Date", "Rețele de Calculatoare", "Analiză Algoritmilor", "Web Development" };
        String[] laboratoare = { "Lab Java Săptămâna ", "Lab SO #", "Lab BD Exercițiul ", "Proiect Web Etapa " };
        String[] descrieri = {
                "Trebuie să finalizez documentația și să testez codul.",
                "De recapitulat cursurile 1-5 pentru test.",
                "Implementare funcționalități de bază.",
                "Rezolvare probleme de la seminar.",
                "Pregătire prezentare finală.",
                "Studiu individual pentru examen."
        };

        for (int i = 0; i < count; i++) {
            Activity activity = new Activity();
            activity.setUser(user);

            // Categorie aleatorie
            CategoryType category = CategoryType.values()[random.nextInt(CategoryType.values().length)];
            activity.setCategory(category);

            // Generare titlu si descriere
            if (category == CategoryType.CURS || category == CategoryType.EXAMEN) {
                activity.setTitle(category.getDisplayName() + ": " + cursuri[random.nextInt(cursuri.length)]);
            } else {
                activity.setTitle(laboratoare[random.nextInt(laboratoare.length)] + (random.nextInt(10) + 1));
            }
            activity.setDescription(descrieri[random.nextInt(descrieri.length)]);

            // Prioritate aleatorie
            activity.setPriority(random.nextInt(5) + 1);

            // Status si date
            boolean isPast = random.nextBoolean();
            LocalDateTime startDate;
            LocalDateTime dueDate;

            // Generare ora si minut
            int randomHour = 8 + random.nextInt(12); // 08:00 - 20:00
            int randomMinute = random.nextInt(4) * 15; // 0, 15, 30, 45

            if (isPast) {
                // Activitate din trecut
                startDate = LocalDateTime.now().minusDays(random.nextInt(30) + 1)
                        .withHour(randomHour).withMinute(randomMinute);
                dueDate = startDate.plusHours(random.nextInt(48) + 2);

                // 70% sanse sa fie finalizata
                if (random.nextInt(10) < 7) {
                    activity.setStatus(ActivityStatus.FINISHED);
                } else {
                    activity.setStatus(random.nextBoolean() ? ActivityStatus.IN_PROGRESS : ActivityStatus.SUSPENDED);
                }
            } else {
                // Activitate viitoare
                startDate = LocalDateTime.now().plusDays(random.nextInt(20)) // 0 to 20 days in future
                        .withHour(randomHour).withMinute(randomMinute);
                dueDate = startDate.plusHours(random.nextInt(48) + 3);

                // Status initial
                activity.setStatus(ActivityStatus.IN_PROGRESS);

                // Sansa mica sa fie deja gata
                if (random.nextInt(20) == 0)
                    activity.setStatus(ActivityStatus.FINISHED);
            }

            activity.setStartDate(startDate);
            activity.setDueDate(dueDate);

            // Timpi creare/actualizare
            activity.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(40)));
            activity.setUpdatedAt(LocalDateTime.now());

            // Adaugare indicatori progres
            int numIndicators = random.nextInt(4); // 0 to 3 indicators
            for (int k = 1; k <= numIndicators; k++) {
                com.madar.activitymanager.model.ProgressIndicator indicator = new com.madar.activitymanager.model.ProgressIndicator();
                indicator.setName("Etapa " + k + ": " + (k == 1 ? "Studiu" : (k == 2 ? "Implementare" : "Testare")));
                indicator.setActivity(activity);

                // Daca activitatea e gata, marcam toti indicatorii
                if (activity.getStatus() == ActivityStatus.FINISHED) {
                    indicator.setCompleted(true);
                } else {
                    indicator.setCompleted(random.nextBoolean());
                }

                activity.addProgressIndicator(indicator);
            }

            activities.add(activity);
        }

        activityRepository.saveAll(activities);

        redirectAttributes.addFlashAttribute("success", "Au fost generate cu succes " + count + " activități demo!");
        return "redirect:/dashboard";
    }
}
