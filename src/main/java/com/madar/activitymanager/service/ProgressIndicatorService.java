/**
 * Clasa serviciu pentru gestionarea indicatorilor de progres
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.service;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.ProgressIndicator;
import com.madar.activitymanager.model.User;
import com.madar.activitymanager.repository.ProgressIndicatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProgressIndicatorService {

    private final ProgressIndicatorRepository progressIndicatorRepository;
    private final ActivityService activityService;

    @Autowired
    public ProgressIndicatorService(ProgressIndicatorRepository progressIndicatorRepository,
            ActivityService activityService) {
        this.progressIndicatorRepository = progressIndicatorRepository;
        this.activityService = activityService;
    }

    /**
     * Gaseste toti indicatorii pentru o activitate
     */
    public List<ProgressIndicator> findByActivityId(Long activityId) {
        return progressIndicatorRepository.findByActivityId(activityId);
    }

    /**
     * Gaseste un indicator dupa ID
     */
    public Optional<ProgressIndicator> findById(Long id) {
        return progressIndicatorRepository.findById(id);
    }

    /**
     * Adauga un nou indicator la o activitate
     */
    @Transactional
    public ProgressIndicator addIndicator(Long activityId, String name, User user) {
        Activity activity = activityService.findByIdAndUser(activityId, user)
                .orElseThrow(() -> new IllegalArgumentException("Activitatea nu a fost găsită"));

        // Validare manuala
        if (name == null || name.trim().length() < 2) {
            throw new IllegalArgumentException("Numele indicatorului trebuie să aibă cel puțin 2 caractere");
        }

        ProgressIndicator indicator = new ProgressIndicator(name.trim());
        indicator.setActivity(activity);

        return progressIndicatorRepository.save(indicator);
    }

    /**
     * Marcheaza un indicator ca completat sau necompletat
     */
    @Transactional
    public ProgressIndicator toggleCompleted(Long indicatorId, User user) {
        ProgressIndicator indicator = progressIndicatorRepository.findById(indicatorId)
                .orElseThrow(() -> new IllegalArgumentException("Indicatorul nu a fost găsit"));

        // Verificare proprietar
        if (!indicator.getActivity().getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Nu aveți acces la acest indicator");
        }

        indicator.setCompleted(!indicator.getCompleted());
        return progressIndicatorRepository.save(indicator);
    }

    /**
     * Sterge un indicator
     */
    @Transactional
    public void delete(Long indicatorId, User user) {
        ProgressIndicator indicator = progressIndicatorRepository.findById(indicatorId)
                .orElseThrow(() -> new IllegalArgumentException("Indicatorul nu a fost găsit"));

        // Verificare proprietar
        if (!indicator.getActivity().getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Nu aveți acces la acest indicator");
        }

        progressIndicatorRepository.delete(indicator);
    }
}
