package matchback.repository;

import java.util.ArrayList;
import java.util.List;

/** Minimal CSV escaping/parser supporting commas, quotes and embedded newlines. */
public final class CsvSupport {
    private CsvSupport() { }

    public static String format(List<String> fields) {
        List<String> escaped = new ArrayList<>();
        for (String value : fields) {
            String s = value == null ? "" : value;
            escaped.add("\"" + s.replace("\"", "\"\"") + "\"");
        }
        return String.join(",", escaped);
    }

    public static List<List<String>> parse(String content) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < content.length() && content.charAt(i + 1) == '"') {
                    field.append('"'); i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                if (field.length() != 0) throw new IllegalArgumentException("Invalid CSV quote");
                quoted = true;
            } else if (c == ',') {
                row.add(field.toString()); field.setLength(0);
            } else if (c == '\n') {
                row.add(field.toString()); field.setLength(0);
                if (!(row.size() == 1 && row.get(0).isEmpty())) rows.add(row);
                row = new ArrayList<>();
            } else if (c != '\r') {
                field.append(c);
            }
        }
        if (quoted) throw new IllegalArgumentException("Unterminated quoted CSV field");
        if (field.length() != 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }
}
