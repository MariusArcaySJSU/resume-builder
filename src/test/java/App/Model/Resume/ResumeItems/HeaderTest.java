package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

class HeaderTest {

    @Test
    void invalidWhenNameBlank() {
        Header header = new Header("   ", "408-555-0100", "jordan@example.com", new ArrayList<>());

        assertFalse(header.isValid());
    }
}
