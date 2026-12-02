package App.Model.Manifesto;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import App.Model.Resume.Resume;
import App.Model.Resume.ResumeItems.EducationGroup;
import App.Model.Resume.ResumeItems.Experience;
import App.Model.Resume.ResumeItems.ExperienceGroup;
import App.Model.Resume.ResumeItems.Header;
import App.Model.Resume.ResumeItems.ProjectGroup;
import App.Model.Resume.ResumeItems.TechnicalSkillsGroup;

// Manifesto always saves to resume/manifestos/, so delete the test file afterwards
class ManifestoTest {

    private static final Path FILE = Path.of("resume/manifestos/junit_test_student.json");

    @AfterEach
    void deleteTestFile() throws Exception {
        Files.deleteIfExists(FILE);
    }

    @Test
    void saveAndLoad() throws Exception {
        Header header = new Header("Junit Test Student", "408-555-0100", "test@example.com", new ArrayList<>());
        Experience job = new Experience("Intern", "Acme", new ArrayList<>(List.of("Fixed bugs")),
                "San Jose, CA", LocalDate.of(2025, 6, 1));
        Resume original = new Resume(header,
                new EducationGroup(new ArrayList<>()),
                new ExperienceGroup(new ArrayList<>(List.of(job))),
                new ProjectGroup(new ArrayList<>()),
                new TechnicalSkillsGroup(new ArrayList<>()));

        new Manifesto(original).saveManifestoFile();
        Resume loaded = new Manifesto("Junit Test Student").generateResume();

        for (int i = 0; i < original.getItems().size(); i++) {
            assertEquals(original.getItems().get(i).toJSON(), loaded.getItems().get(i).toJSON());
        }
    }
}
