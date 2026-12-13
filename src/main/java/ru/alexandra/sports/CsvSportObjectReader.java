package ru.alexandra.sports;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CsvSportObjectReader {
    private CsvSportObjectReader() { }

    public static List<SportObject> read(Path file) throws IOException {
        List<SportObject> result = new ArrayList<SportObject>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) throw new IOException("CSV-файл пуст: " + file);
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                List<String> values = split(line);
                if (values.size() != 7) {
                    throw new IOException("Строка " + lineNumber + ": ожидалось 7 столбцов, получено " + values.size());
                }
                try {
                    result.add(new SportObject(Integer.parseInt(values.get(0).trim()), values.get(1), values.get(2),
                            values.get(3), values.get(4), values.get(5), Integer.parseInt(values.get(6).trim())));
                } catch (NumberFormatException ex) {
                    throw new IOException("Строка " + lineNumber + ": неверное число", ex);
                }
            }
        }
        return result;
    }

    private static List<String> split(String line) throws IOException {
        List<String> result = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                result.add(clean(field.toString()));
                field.setLength(0);
            } else {
                field.append(ch);
            }
        }
        if (quoted) throw new IOException("Незакрытая кавычка в CSV-строке");
        result.add(clean(field.toString()));
        return result;
    }

    private static String clean(String value) {
        String result = value.trim();
        return result.startsWith("\uFEFF") ? result.substring(1) : result;
    }
}
