package com.incidenttracker.util;

import java.util.ArrayList;
import java.util.List;

public class CsvUtils {
    // Escape a value for CSV (commas/newlines/quotes)
    public static String esc(String val) {
        if (val == null) return "";
        boolean mustQuote = val.contains(",") || val.contains("\n") || val.contains("\"");
        String v = val.replace("\"", "\"\"");
        return mustQuote ? "\"" + v + "\"" : v;
    }

    // Parse one CSV line into fields (handles quotes and escaped quotes)
    public static List<String> parse(String line) {
        List<String> out = new ArrayList<>();
        if (line == null || line.isEmpty()) {
            out.add("");
            return out;
        }
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '\"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                        sb.append('\"'); // escaped quote
                        i++;
                    } else {
                        inQuotes = false; // end quote
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == ',') {
                    out.add(sb.toString());
                    sb.setLength(0);
                } else if (c == '\"') {
                    inQuotes = true;
                } else {
                    sb.append(c);
                }
            }
        }
        out.add(sb.toString());
        return out;
    }
}
