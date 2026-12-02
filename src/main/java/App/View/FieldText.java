package App.View;

import java.util.ArrayList;
import java.util.List;

/** Converts between text field contents and lists (one bullet per line, or comma separated). */
final class FieldText {

    private FieldText() {
    }

    /** Each non-blank line becomes one entry. */
    static ArrayList<String> lines(String text) {
        return split(text, "\\R");
    }

    /** Each non-blank comma separated value becomes one entry. */
    static ArrayList<String> commaList(String text) {
        return split(text, ",");
    }

    static String joinLines(List<String> items) {
        return String.join("\n", items);
    }

    static String joinComma(List<String> items) {
        return String.join(", ", items);
    }

    private static ArrayList<String> split(String text, String separatorRegex) {
        ArrayList<String> result = new ArrayList<>();
        if (text == null) return result;

        for (String part : text.split(separatorRegex)) {
            if (!part.isBlank()) result.add(part.trim());
        }

        return result;
    }
}
