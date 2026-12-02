package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ExperienceTest {

    @Test
    void validWithNullEndDate() {
        // the 5-argument constructor is for a current job (no end date)
        Experience experience = new Experience("Intern", "Acme", new ArrayList<>(List.of("Fixed bugs")),
                "San Jose, CA", LocalDate.of(2025, 6, 1));

        assertNull(experience.endDate);
        assertTrue(experience.isValid());
    }
}
