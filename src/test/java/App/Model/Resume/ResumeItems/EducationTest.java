package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class EducationTest {

    private Education makeEducation(String institution, ArrayList<String> degrees) {
        return new Education(institution, degrees, "San Jose, CA",
                LocalDate.of(2022, 8, 20), LocalDate.of(2024, 5, 20));
    }

    @Test
    void invalidWhenInstitutionBlank() {
        assertFalse(makeEducation(" ", new ArrayList<>(List.of("B.S. Computer Science"))).isValid());
    }

    @Test
    void invalidWhenNoDegrees() {
        assertFalse(makeEducation("San Jose State University", new ArrayList<>()).isValid());
    }
}
