package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

class TechnicalSkillsTest {

    @Test
    void invalidWhenNoSkills() {
        assertFalse(new TechnicalSkills("Languages", new ArrayList<>()).isValid());
    }
}
