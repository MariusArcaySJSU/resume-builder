package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ResumeItemGroupTest {

    private TechnicalSkills skills(String... names) {
        return new TechnicalSkills("Languages", new ArrayList<>(List.of(names)));
    }

    @Test
    void invalidIfAnyChildInvalid() {
        TechnicalSkillsGroup group = new TechnicalSkillsGroup(new ArrayList<>(List.of(skills("Java"), skills())));

        assertFalse(group.isValid());
    }

    @Test
    void toLatexUsesSubHeadingList() {
        Education education = new Education("San Jose State University", new ArrayList<>(List.of("B.S. CS")),
                "San Jose, CA", LocalDate.of(2022, 8, 1), LocalDate.of(2026, 5, 1));

        String latex = new EducationGroup(new ArrayList<>(List.of(education))).toLatex();

        assertTrue(latex.startsWith("\\section{Education}"));
        assertTrue(latex.contains("\\resumeSubHeadingListStart"));
        assertTrue(latex.contains("\\resumeSubHeadingListEnd"));
    }

    @Test
    void technicalSkillsUsesSmallItemize() {
        String latex = new TechnicalSkillsGroup(new ArrayList<>(List.of(skills("Java")))).toLatex();

        assertTrue(latex.startsWith("\\section{Technical Skills}"));
        assertTrue(latex.contains("\\small{\\item{"));
        assertFalse(latex.contains("\\resumeSubHeadingListStart"));
    }

    @Test
    void toJsonKeyNames() {
        assertTrue(new EducationGroup(new ArrayList<>()).toJSON().startsWith("\"education\": ["));
        assertTrue(new ExperienceGroup(new ArrayList<>()).toJSON().startsWith("\"experience\": ["));
        assertTrue(new ProjectGroup(new ArrayList<>()).toJSON().startsWith("\"project\": ["));
        assertTrue(new TechnicalSkillsGroup(new ArrayList<>()).toJSON().startsWith("\"technical_skills\": ["));
    }
}
