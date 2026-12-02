package App.Model.Resume.ResumeItems;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

public abstract class ResumeItem {

    public static final String INDENTATION = "    ";
    public abstract boolean isValid();
    public abstract String toLatex();
    public abstract String toJSON();

    // e.g. "Aug. 2024", "May 2025". End dates in the future get "(Expected)", a missing end date is "Present"
    protected String getResumeFormattedDate(LocalDate date, boolean isEndDate) {

        if (date == null) return "Present";

        String shortMonth = date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String formattedMonth = date.getMonth() == Month.MAY ? shortMonth : shortMonth + ".";
        boolean expected = isEndDate && date.isAfter(LocalDate.now());

        return formattedMonth + " " + date.getYear() + (expected ? " (Expected)" : "");

    }

    protected String getResumeFormattedDateRange(LocalDate startDate, LocalDate endDate) {
        return getResumeFormattedDate(startDate, false) + " -- " + getResumeFormattedDate(endDate, true);
    }

    public static String indentText(String text) {
        return text.replaceAll("(?m)^", INDENTATION);
    }

    public static String indentText(int times, String text) {
        assert (times > 0);
        String result = text;

        for (int i = 0; i < times; ++i) {
            result = indentText(result);
        }

        return result;
    }

    protected static String descriptionToLatex(ArrayList<String> description) {
        String latex = "";

        for (String bulletPoint : description) {
            latex += "\\resumeItem{" + sanitizeLatex(bulletPoint) + "}\n";
        }

        return latex;
    }

    protected static String safeDateToString(LocalDate date) {
        if (date == null) return "null";
        return date.toString();
    }

    // Escapes text so it can be placed inside a JSON string
    protected static String sanitizeJSON(String text) {

        String trimmed = text.trim();

        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }

        return sb.toString();
    }

    // Escapes a URL for use inside \href{...}. hyperref takes most characters literally, only # and % need a backslash
    protected static String sanitizeUrl(String url) {

        StringBuilder sb = new StringBuilder(url.length());
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            switch (c) {
                case '#':
                    sb.append("\\#");
                    break;
                case '%':
                    sb.append("\\%");
                    break;
                case '\\':
                    sb.append("\\%5C");
                    break;
                case '{':
                    sb.append("\\%7B");
                    break;
                case '}':
                    sb.append("\\%7D");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }

        return sb.toString();
    }

    // Sanitizes latex escape characters with a blacklash so it doesn't crash latex
    protected static String sanitizeLatex(String text) {

        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\textbackslash{}");
                    break;
                case '{':
                    sb.append("\\{");
                    break;
                case '}':
                    sb.append("\\}");
                    break;
                case '$':
                    sb.append("\\$");
                    break;
                case '&':
                    sb.append("\\&");
                    break;
                case '#':
                    sb.append("\\#");
                    break;
                case '^':
                    sb.append("\\textasciicircum{}");
                    break;
                case '_':
                    sb.append("\\_");
                    break;
                case '~':
                    sb.append("\\textasciitilde{}");
                    break;
                case '%':
                    sb.append("\\%");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }

        return sb.toString();
    }

}
