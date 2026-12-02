package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ProjectTest {

    private final ArrayList<String> tech = new ArrayList<>(List.of("Java", "JavaFX"));
    private final ArrayList<String> bullets = new ArrayList<>(List.of("Built a resume builder"));

    @Test
    void validWithoutDatesWhenDisplayDateFalse() {
        Project project = new Project("Resume Builder", tech, bullets);

        assertFalse(project.displayDate);
        assertTrue(project.isValid());
    }

    @Test
    void invalidWithoutStartDateWhenDisplayDateTrue() {
        Project project = new Project("Resume Builder", tech, bullets, null, null, true);

        assertFalse(project.isValid());
    }
}
