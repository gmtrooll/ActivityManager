package com.madar.activitymanager;

import com.madar.activitymanager.model.Activity;
import com.madar.activitymanager.model.ActivityStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Clasa de test pentru Activity Model
 * /**
 * Clasa de test pentru Activity Model
 * Teste unitare
 * 
 * @author Madar Gabriel
 * @version 10 Ianuarie 2026
 */
class ActivityManagerTest {

    private Activity activity;

    @BeforeEach
    void setUp() {
        activity = new Activity();
        activity.setTitle("Test Activity");
        activity.setStatus(ActivityStatus.IN_PROGRESS);
    }

    /**
     * Verificare setteri si getteri
     */
    @Test
    void testSetAndGetTitle() {
        String expected = "New Title";
        activity.setTitle(expected);

        // Assert
        assertEquals(expected, activity.getTitle(), "Titlul ar trebui sa fie cel setat");
    }

    /**
     * Verificam conditiile pentru urgenta
     */
    @Test
    void testIsUrgent_WhenStartedAndDueSoon_ShouldBeTrue() {
        // setam data de start in trecut
        activity.setStartDate(LocalDateTime.now().minusHours(1));
        // Due in 23 hours (less than 1 day)
        activity.setDueDate(LocalDateTime.now().plusHours(23));

        assertTrue(activity.isUrgent(), "Activitatea ar trebui sa fie urgenta");
    }

    @Test
    void testIsUrgent_WhenNotStarted_ShouldBeFalse() {
        // Starts in future
        activity.setStartDate(LocalDateTime.now().plusHours(5));
        // Due in 23 hours (Due date is close, but not started yet)
        activity.setDueDate(LocalDateTime.now().plusHours(23));

        assertFalse(activity.isUrgent(), "NU ar trebui sa fie urgenta daca nu a inceput inca");
    }

    @Test
    void testIsUrgent_WhenDueFarAway_ShouldBeFalse() {
        activity.setStartDate(LocalDateTime.now().minusHours(1));
        // Due in 2 days
        activity.setDueDate(LocalDateTime.now().plusDays(2));

        assertFalse(activity.isUrgent(), "NU ar trebui sa fie urgenta daca scade peste 2 zile");
    }

    /**
     * Testeaza logica de Depasire (Overdue)
     */
    @Test
    void testIsOverdue_WhenPastDueDate_ShouldBeTrue() {
        activity.setDueDate(LocalDateTime.now().minusHours(1));
        assertTrue(activity.isOverdue(), "Ar trebui sa fie overdue");
    }

    @Test
    void testIsOverdue_WhenFinished_ShouldBeFalse() {
        activity.setDueDate(LocalDateTime.now().minusHours(1));
        activity.setStatus(ActivityStatus.FINISHED);

        // Even if date is passed, if status is FINISHED, it is NOT overdue
        assertFalse(activity.isOverdue(), "Activitatile finalizate nu sunt overdue");
    }

    /**
     * Test calcul progres
     */
    @Test
    void testProgressPercentage_Calculation() {
        com.madar.activitymanager.model.ProgressIndicator p1 = new com.madar.activitymanager.model.ProgressIndicator();
        p1.setCompleted(true);
        activity.addProgressIndicator(p1);

        com.madar.activitymanager.model.ProgressIndicator p2 = new com.madar.activitymanager.model.ProgressIndicator();
        p2.setCompleted(false);
        activity.addProgressIndicator(p2);

        // 1 out of 2 completed = 50%
        assertEquals(50, activity.getProgressPercentage(), "Progresul ar trebui sa fie 50%");
    }

    @Test
    void testProgressPercentage_WhenFinished_ShouldBe100() {
        activity.setStatus(ActivityStatus.FINISHED);
        // No indicators, but finished status -> 100%
        assertEquals(100, activity.getProgressPercentage(), "Activitatea finalizata ar trebui sa aiba 100%");
    }

    @Test
    void testAddProgressIndicator_BiDirectional() {
        com.madar.activitymanager.model.ProgressIndicator p1 = new com.madar.activitymanager.model.ProgressIndicator();
        activity.addProgressIndicator(p1);

        assertTrue(activity.getProgressIndicators().contains(p1), "Lista ar trebui sa contina indicatorul");
        assertEquals(activity, p1.getActivity(), "Indicatorul ar trebui sa aiba referinta catre activitate");
    }
}
