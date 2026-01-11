/**
 * Service pentru logica de business (activitati)
 * Include validari si operatii pe baza de date
 * @author Madar Gabriel
 * @version 02 Ianuarie 2026
 */
package com.madar.activitymanager.service;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.ActivityStatus;
import com.madar.activitymanager.model.CategoryType;
import com.madar.activitymanager.model.ProgressIndicator;
import com.madar.activitymanager.model.User;
import com.madar.activitymanager.repository.ActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    // Timp executie filtrare (pentru cerinta bonus)
    private long lastFilterExecutionTimeNanos;

    @Autowired
    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    /**
     * Obtine toate activitatile unui utilizator
     */
    public List<Activity> findAllByUser(User user) {
        return activityRepository.findByUserId(user.getId());
    }

    /**
     * Gaseste o activitate dupa ID cu verificare de proprietar
     */
    public Optional<Activity> findByIdAndUser(Long id, User user) {
        return activityRepository.findById(id)
                .filter(activity -> activity.getUser().getId().equals(user.getId()));
    }

    /**
     * Salvare activitate cu validari
     */
    @Transactional
    public Activity save(Activity activity, User user) {
        // Validare manuala: titlu
        if (activity.getTitle() == null || activity.getTitle().trim().length() < 3) {
            throw new IllegalArgumentException("Titlul trebuie să aibă cel puțin 3 caractere");
        }

        // Validare manuala: date
        if (activity.getStartDate() == null) {
            throw new IllegalArgumentException("Data de start este obligatorie");
        }
        if (activity.getDueDate() == null) {
            throw new IllegalArgumentException("Data scadentă este obligatorie");
        }

        // Validare manuala: dueDate > startDate
        if (activity.getDueDate().isBefore(activity.getStartDate())) {
            throw new IllegalArgumentException("Data scadentă trebuie să fie după data de start");
        }

        // Validare manuala: categoria (poate fi enum sau custom)
        if (activity.getCategory() == null &&
                (activity.getCustomCategoryName() == null || activity.getCustomCategoryName().trim().isEmpty())) {
            throw new IllegalArgumentException("Categoria este obligatorie");
        }

        // Validare manuala: prioritate
        if (activity.getPriority() == null || activity.getPriority() < 1 || activity.getPriority() > 5) {
            throw new IllegalArgumentException("Prioritatea trebuie să fie între 1 și 5");
        }

        activity.setUser(user);
        if (activity.getStatus() == null) {
            activity.setStatus(ActivityStatus.IN_PROGRESS);
        }

        return activityRepository.save(activity);
    }

    /**
     * Actualizeaza o activitate existenta cu validare
     */
    @Transactional
    public Activity update(Long id, Activity updatedActivity, User user) {
        Activity existing = findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        // Validare manuala: titlu
        if (updatedActivity.getTitle() == null || updatedActivity.getTitle().trim().length() < 3) {
            throw new IllegalArgumentException("Titlul trebuie să aibă cel puțin 3 caractere");
        }

        // Validare manuala: date
        if (updatedActivity.getStartDate() == null || updatedActivity.getDueDate() == null) {
            throw new IllegalArgumentException("Datele sunt obligatorii");
        }

        if (updatedActivity.getDueDate().isBefore(updatedActivity.getStartDate())) {
            throw new IllegalArgumentException("Data scadentă trebuie să fie după data de start");
        }

        existing.setTitle(updatedActivity.getTitle());
        existing.setDescription(updatedActivity.getDescription());
        existing.setCategory(updatedActivity.getCategory());
        existing.setCustomCategoryName(updatedActivity.getCustomCategoryName());
        existing.setStartDate(updatedActivity.getStartDate());
        existing.setDueDate(updatedActivity.getDueDate());
        existing.setPriority(updatedActivity.getPriority());
        existing.setUpdatedAt(LocalDateTime.now());

        return activityRepository.save(existing);
    }

    /**
     * Schimba statusul unei activitati cu logica speciala pentru Repeat/Finish
     */
    @Transactional
    public Activity changeStatus(Long id, ActivityStatus newStatus, User user) {
        Activity activity = findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        // Logic for REPEAT (Finished -> In Progress)
        if (activity.getStatus() == ActivityStatus.FINISHED && newStatus == ActivityStatus.IN_PROGRESS) {
            // Reset all indicators to uncompleted
            for (ProgressIndicator indicator : activity.getProgressIndicators()) {
                indicator.setCompleted(false);
            }
            // Reset dates: start = NOW, due = start + 7 days
            LocalDateTime newStart = LocalDateTime.now();
            activity.setStartDate(newStart);
            activity.setDueDate(newStart.plusWeeks(1));
        }

        // Logic for FINISH (Any -> Finished)
        if (newStatus == ActivityStatus.FINISHED) {
            // Mark all indicators as completed
            for (ProgressIndicator indicator : activity.getProgressIndicators()) {
                indicator.setCompleted(true);
            }
        }

        activity.setStatus(newStatus);
        return activityRepository.save(activity);
    }

    /**
     * Sterge o activitate (necesita confirmare in controller)
     */
    @Transactional
    public void delete(Long id, User user) {
        Activity activity = findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        activityRepository.delete(activity);
    }

    /**
     * Filtreaza si sorteaza activitatile folosind Java Streams
     * Masoara timpul de executie pentru bonus
     */
    public List<Activity> filterAndSort(User user, String categoryFilter, ActivityStatus status,
            String search, String sortBy, String sortDir) {
        long startTime = System.nanoTime();

        List<Activity> activities = findAllByUser(user);

        // Filtrare folosind Java Streams
        var stream = activities.stream();

        // Filtru dupa categorie (suporta Enum si Custom)
        if (categoryFilter != null && !categoryFilter.isEmpty()) {
            if (categoryFilter.startsWith("CUSTOM:")) {
                String customName = categoryFilter.substring(7);
                stream = stream.filter(a -> customName.equals(a.getCustomCategoryName()));
            } else {
                try {
                    CategoryType enumCategory = CategoryType.valueOf(categoryFilter);
                    stream = stream.filter(a -> a.getCategory() == enumCategory);
                } catch (IllegalArgumentException e) {
                    // Ignora, poate fi o categorie invalida
                }
            }
        }

        // Filtru dupa status
        if (status != null) {
            stream = stream.filter(a -> a.getStatus() == status);
        }

        // Filtru dupa cautare (titlu sau descriere)
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            stream = stream.filter(a -> (a.getTitle() != null && a.getTitle().toLowerCase().contains(searchLower)) ||
                    (a.getDescription() != null && a.getDescription().toLowerCase().contains(searchLower)));
        }

        // Sortare folosind Java Streams
        Comparator<Activity> comparator = getComparator(sortBy);
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }
        stream = stream.sorted(comparator);

        List<Activity> result = stream.collect(Collectors.toList());

        // Salvam timpul de executie
        this.lastFilterExecutionTimeNanos = System.nanoTime() - startTime;

        return result;
    }

    /**
     * Returneaza comparatorul pentru sortare
     */
    private Comparator<Activity> getComparator(String sortBy) {
        if (sortBy == null) {
            sortBy = "dueDate";
        }

        return switch (sortBy.toLowerCase()) {
            case "title" -> Comparator.comparing(Activity::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));
            case "priority" ->
                Comparator.comparing(Activity::getPriority, Comparator.nullsLast(Comparator.naturalOrder()));
            case "status" -> Comparator.comparing(a -> a.getStatus().name());
            case "category" -> Comparator.comparing(Activity::getCategoryDisplayName,
                    Comparator.nullsLast(String::compareToIgnoreCase));
            case "startdate" ->
                Comparator.comparing(Activity::getStartDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "createdat" ->
                Comparator.comparing(Activity::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator.comparing(Activity::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()));
        };
    }

    /**
     * Returneaza timpul ultimei operatii de filtrare in milisecunde
     */
    public double getLastFilterExecutionTimeMs() {
        return lastFilterExecutionTimeNanos / 1_000_000.0;
    }

    /**
     * Obtine statisticile utilizatorului
     */
    public Map<String, Object> getStatistics(User user) {
        Map<String, Object> stats = new HashMap<>();

        // Get all activities but filter for stats
        // Exclude unstarted activities (future plans) from score/rate calculations
        List<Activity> rawActivities = findAllByUser(user);
        LocalDateTime now = LocalDateTime.now();
        List<Activity> allActivities = rawActivities.stream()
                .filter(a -> a.getStatus() == ActivityStatus.FINISHED || !a.getStartDate().isAfter(now))
                .collect(Collectors.toList());

        // Total activitati
        stats.put("total", allActivities.size());

        // Numar pe fiecare status
        for (ActivityStatus status : ActivityStatus.values()) {
            long count = allActivities.stream()
                    .filter(a -> a.getStatus() == status)
                    .count();
            stats.put(status.name().toLowerCase(), count);
        }

        // Rata de completare
        long finished = allActivities.stream()
                .filter(a -> a.getStatus() == ActivityStatus.FINISHED)
                .count();
        double completionRate = allActivities.isEmpty() ? 0 : (finished * 100.0) / allActivities.size();
        stats.put("completionRate", Math.round(completionRate * 10) / 10.0);

        // Activitati urgente (scadente in 3 zile)
        long urgent = allActivities.stream()
                .filter(Activity::isUrgent)
                .count();
        stats.put("urgent", urgent);

        // Activitati depasite
        long overdue = allActivities.stream()
                .filter(Activity::isOverdue)
                .count();
        stats.put("overdue", overdue);

        // Progres mediu
        double avgProgress = allActivities.stream()
                .filter(a -> a.getStatus() != ActivityStatus.FINISHED)
                .mapToInt(Activity::getProgressPercentage)
                .average()
                .orElse(0);
        stats.put("averageProgress", Math.round(avgProgress));

        // Distributie pe categorii (sortata descrescator dupa numar)
        Map<String, Long> categoryDistribution = allActivities.stream()
                .collect(Collectors.groupingBy(Activity::getCategoryDisplayName, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
        stats.put("categoryDistribution", categoryDistribution);

        // Focus Score: Activitati cu prioritate 5 finalizate
        long highPriorityTotal = allActivities.stream().filter(a -> a.getPriority() == 5).count();
        long highPriorityFinished = allActivities.stream()
                .filter(a -> a.getPriority() == 5 && a.getStatus() == ActivityStatus.FINISHED).count();
        stats.put("focusScore", highPriorityTotal == 0 ? 0 : (highPriorityFinished * 100) / highPriorityTotal);
        stats.put("highPriorityFinished", highPriorityFinished);

        // Productivity Score (Calcul Simplu: (CompletionRate + OnTimeRate) / 2)
        // OnTime = Finished activites with updatedAt <= dueDate
        long finishedOnTime = allActivities.stream()
                .filter(a -> a.getStatus() == ActivityStatus.FINISHED)
                .filter(a -> {
                    if (a.getDueDate() == null)
                        return true;
                    // Fallback to createdAt if updatedAt is null (shouldn't happen)
                    LocalDateTime completionTime = a.getUpdatedAt() != null ? a.getUpdatedAt() : a.getCreatedAt();
                    return !completionTime.isAfter(a.getDueDate());
                })
                .count();

        // OnTimeRate relative to TOTAL RELEVANT activities
        double onTimeRate = allActivities.isEmpty() ? 0 : (finishedOnTime * 100.0) / allActivities.size();

        // Formula 3 (Revised): "Ponderat" (80% Completare + 20% Punctualitate)
        // Ensure max is 100% naturally.
        double productivityScore = (completionRate * 0.8) + (onTimeRate * 0.2);
        stats.put("productivityScore", Math.round(productivityScore));

        return stats;
    }

    /**
     * Obtine Agenda Zilei: Activitati care au inceput deja (startDate <= ACUM) si
     * nu sunt finalizate.
     * Suporta sortare dinamica.
     */
    public List<Activity> getTodayAgenda(User user, String sort) {
        LocalDateTime now = LocalDateTime.now();

        // Filtrare: Doar ce a inceput si NU e FINISHED
        var stream = findAllByUser(user).stream()
                .filter(a -> a.getStatus() != ActivityStatus.FINISHED)
                .filter(a -> a.getStartDate().isBefore(now) || a.getStartDate().isEqual(now));

        // Sortare
        Comparator<Activity> comparator;
        // Default: Timp ramas (Urgenta), apoi Prioritate
        if ("priority".equalsIgnoreCase(sort)) {
            comparator = Comparator.comparing(Activity::getPriority).reversed()
                    .thenComparing(Activity::getDueDate);
        } else {
            // Default OR "time": Data scadenta crescator, apoi Prioritate desc
            comparator = Comparator.comparing(Activity::getDueDate)
                    .thenComparing(Comparator.comparing(Activity::getPriority).reversed());
        }

        return stream.sorted(comparator).collect(Collectors.toList());
    }

    /**
     * Obtine Activitati Viitoare (Tot ce urmeaza dupa azi)
     * Suporta sortare dinamica.
     */
    public List<Activity> getUpcomingActivities(User user, String sort) {
        LocalDateTime now = LocalDateTime.now();

        // Filtrare: Tot ce e in viitor (startDate > ACUM) si nu e finalizat
        var stream = findAllByUser(user).stream()
                .filter(a -> a.getStatus() != ActivityStatus.FINISHED)
                .filter(a -> a.getStartDate().isAfter(now));

        // Sortare
        Comparator<Activity> comparator;
        if ("priority".equalsIgnoreCase(sort)) {
            // Prioritate desc, apoi Data start
            comparator = Comparator.comparing(Activity::getPriority).reversed()
                    .thenComparing(Activity::getStartDate);
        } else {
            // Default: Data start (Timeline)
            comparator = Comparator.comparing(Activity::getStartDate);
        }

        return stream.sorted(comparator).collect(Collectors.toList());
    }

    /**
     * Obtine Activitati Finalizate (Istoric)
     * Suporta sortare dinamica.
     */
    public List<Activity> getFinishedActivities(User user, String sort) {
        // Filtrare: Doar finalizate
        var stream = findAllByUser(user).stream()
                .filter(a -> a.getStatus() == ActivityStatus.FINISHED);

        // Sortare
        Comparator<Activity> comparator;
        if ("priority".equalsIgnoreCase(sort)) {
            // Prioritate desc, apoi Recente (updatedAt desc)
            comparator = Comparator.comparing(Activity::getPriority).reversed()
                    .thenComparing(Comparator.comparing(Activity::getUpdatedAt).reversed());
        } else {
            // Default: Cele mai recente (updatedAt desc)
            comparator = Comparator.comparing(Activity::getUpdatedAt).reversed();
        }

        return stream.sorted(comparator).collect(Collectors.toList());
    }

    /**
     * Obtine activitatile urgente (next 3 days)
     */
    public List<Activity> getUrgentActivities(User user) {
        return findAllByUser(user).stream()
                .filter(Activity::isUrgent)
                .sorted(Comparator.comparing(Activity::getDueDate))
                .collect(Collectors.toList());
    }

    /**
     * Obtine activitatile depasite
     */
    public List<Activity> getOverdueActivities(User user) {
        return findAllByUser(user).stream()
                .filter(Activity::isOverdue)
                .sorted(Comparator.comparing(Activity::getDueDate))
                .collect(Collectors.toList());
    }
}
