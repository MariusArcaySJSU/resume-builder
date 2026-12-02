package App.Model.Resume.ResumeItems;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ResumeItemTest {

    // any concrete ResumeItem works for calling the date helper
    private final ResumeItem item = new TechnicalSkills("Languages", new ArrayList<>(List.of("Java")));

    @Test
    void sanitizeLatexEscapesSpecialChars() {
        String result = ResumeItem.sanitizeLatex("\\ { } $ & # ^ _ ~ %");

        assertEquals("\\textbackslash{} \\{ \\} \\$ \\& \\# \\textasciicircum{} \\_ \\textasciitilde{} \\%", result);
    }

    @Test
    void sanitizeJsonEscapesQuotesAndBackslash() {
        assertEquals("say \\\"hi\\\" C:\\\\dir", ResumeItem.sanitizeJSON("say \"hi\" C:\\dir"));
    }

    @Test
    void sanitizeJsonSplitsNewlines() {
        // a newline ends the JSON string and starts a new one (a new bullet)
        assertEquals("first\", \"second", ResumeItem.sanitizeJSON("first\nsecond"));
    }

    @Test
    void formattedDateNullIsPresent() {
        assertEquals("Present", item.getResumeFormattedDate(null));
    }

    @Test
    void formattedDateFutureIsExpected() {
        String result = item.getResumeFormattedDate(LocalDate.now().plusYears(1));

        assertTrue(result.endsWith("(Expected)"));
    }

    @Test
    void formattedDateMonthAbbrev() {
        assertEquals("Jan. 2025", item.getResumeFormattedDate(LocalDate.of(2025, 1, 15)));
    }

    @Test
    void indentTextIndentsEveryLine() {
        String result = ResumeItem.indentText("a\nb");

        assertEquals(ResumeItem.INDENTATION + "a\n" + ResumeItem.INDENTATION + "b", result);
    }
}
