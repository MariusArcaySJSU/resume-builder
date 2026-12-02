package App.Model.Resume;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import App.Model.Resume.ResumeItems.Project;

class ResumeTest {

    @Test
    void getInvalidListsClassNames() throws Exception {
        Resume resume = ResumeParserTest.makeResume(true);
        resume.getHeader().name = "";
        Project project = (Project) resume.getProjectGroup().items.get(0);
        project.description.clear();

        assertEquals(List.of("Header", "ProjectGroup"), resume.getInvalid());
    }

    @Test
    void sanitizedNameLowercaseUnderscore() throws Exception {
        assertEquals("jordan_rivera", ResumeParserTest.makeResume(true).getSanitizedCanidateName());
    }
}
