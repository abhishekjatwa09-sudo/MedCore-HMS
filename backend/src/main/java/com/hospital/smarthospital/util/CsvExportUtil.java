package com.hospital.smarthospital.util;

import java.util.List;

public final class CsvExportUtil {

    private CsvExportUtil() {}

    public static String toCsv(List<String> headers, List<List<String>> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append(joinRow(headers)).append("\n");
        for (List<String> row : rows) {
            sb.append(joinRow(row)).append("\n");
        }
        return sb.toString();
    }

    private static String joinRow(List<String> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(escapeCsv(values.get(i)));
        }
        return sb.toString();
    }

    private static String escapeCsv(String value) {
        if (value == null) return "\"\"";
        String cleaned = value.replace("\"", "\"\"");
        return "\"" + cleaned + "\"";
    }
}
