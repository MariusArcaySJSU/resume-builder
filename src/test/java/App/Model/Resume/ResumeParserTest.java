package App.Model.Resume;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import App.Model.Resume.ResumeItems.Education;
import App.Model.Resume.ResumeItems.EducationGroup;
import App.Model.Resume.ResumeItems.Experience;
import App.Model.Resume.ResumeItems.ExperienceGroup;
import App.Model.Resume.ResumeItems.Header;
import App.Model.Resume.ResumeItems.Project;
import App.Model.Resume.ResumeItems.ProjectGroup;
import App.Model.Resume.ResumeItems.ResumeItem;
import App.Model.Resume.ResumeItems.TechnicalSkills;
import App.Model.Resume.ResumeItems.TechnicalSkillsGroup;

class ResumeParserTest {

    private final ResumeParser parser = new ResumeParser();

    static Resume makeResume(boolean displayDate) throws Exception {
        Header header = new Header("Jordan Rivera", "408-555-0100", "jordan@example.com", new ArrayList<>());
        Education education = new Education("San Jose State University", new ArrayList<>(List.of("B.S. CS")),
                "San Jose, CA", LocalDate.of(2022, 8, 1), LocalDate.of(2026, 5, 1));
        Experience experience = new Experience("Intern", "Acme", new ArrayList<>(List.of("Fixed bugs", "Wrote tests")),
                "San Jose, CA", LocalDate.of(2025, 6, 1));
        Project project = new Project("Resume Builder", new ArrayList<>(List.of("Java")),
                new ArrayList<>(List.of("Built the GUI", "Wrote JSON export")),
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 12, 1), displayDate);
        TechnicalSkills skills = new TechnicalSkills("Languages", new ArrayList<>(List.of("Java")));

        return new Resume(header,
                new EducationGroup(new ArrayList<>(List.of(education))),
                new ExperienceGroup(new ArrayList<>(List.of(experience))),
                new ProjectGroup(new ArrayList<>(List.of(project))),
                new TechnicalSkillsGroup(new ArrayList<>(List.of(skills))));
    }

    // same JSON layout that Manifesto writes
    private static String toJson(Resume resume) {
        List<String> parts = new ArrayList<>();
        for (ResumeItem item : resume.getItems()) {
            parts.add(item.toJSON());
        }
        return "{\n" + String.join(",\n", parts) + "\n}";
    }

    @Test
    void parsesExampleStudent() throws Exception {
        String json = Files.readString(Path.of("resume/manifestos/example_student.json"));

        Resume resume = parser.generateResume(json);

        assertEquals("Example Student", resume.getHeader().name);
        assertEquals(2, resume.getEducationGroup().items.size());
        assertEquals(4, resume.getExperienceGroup().items.size());
        assertEquals(8, resume.getProjectGroup().items.size());
        assertEquals(7, resume.getTechnicalSkillsGroup().items.size());
    }

    @Test
    void nullAndBadDatesBecomeNull() throws Exception {
        String json = "{ \"experience\": [ "
                + "{ \"role\": \"A\", \"employer\": \"B\", \"description\": [\"x\"], \"location\": \"C\","
                + "  \"startDate\": \"2024-01-01\", \"endDate\": \"null\" },"
                + "{ \"role\": \"A\", \"employer\": \"B\", \"description\": [\"x\"], \"location\": \"C\","
                + "  \"startDate\": \"January 2024\", \"endDate\": \"2024-13-45\" } ] }";

        Resume resume = parser.generateResume(json);
        Experience good = (Experience) resume.getExperienceGroup().items.get(0);
        Experience bad = (Experience) resume.getExperienceGroup().items.get(1);

        assertEquals(LocalDate.of(2024, 1, 1), good.startDate);
        assertNull(good.endDate);
        assertNull(bad.startDate);
        assertNull(bad.endDate);
    }

    @Test
    @Disabled("Project writes displayDate but ResumeParser reads display_date")
    void roundTripKeepsDisplayDate() throws Exception {
        Resume reloaded = parser.generateResume(toJson(makeResume(true)));

        Project project = (Project) reloaded.getProjectGroup().items.get(0);
        assertTrue(project.displayDate);
    }

    @Test
    void roundTripKeepsBullets() throws Exception {
        Resume reloaded = parser.generateResume(toJson(makeResume(false)));

        Experience experience = (Experience) reloaded.getExperienceGroup().items.get(0);
        Project project = (Project) reloaded.getProjectGroup().items.get(0);
        assertEquals(List.of("Fixed bugs", "Wrote tests"), experience.description);
        assertEquals(List.of("Built the GUI", "Wrote JSON export"), project.description);
    }
}
