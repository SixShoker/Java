package JavaW.Practice7;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Task8 {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task8");
        Path file = dir.resolve("enrollments-big.txt");
        generate(file, 120_000);
        System.out.println("файл: " + file);
        System.out.println("размер: " + Files.size(file) + " байт, строк: " + 120_000);

        System.out.println("--- отмена после порога ошибок ---");
        ImportStats cancelled = importFile(file, 25, 5);
        print(cancelled);

        System.out.println("--- полный потоковый импорт ---");
        ImportStats complete = importFile(file, 1_000, 5);
        print(complete);
        System.out.println("readAllLines не используется: память ограничена буфером и счётчиками");
    }

    static void print(ImportStats stats) {
        System.out.println("прочитано строк: " + stats.linesRead());
        System.out.println("принято: " + stats.accepted() + ", отклонено: " + stats.rejected());
        System.out.println("отменено: " + stats.cancelled() + ", ошибок сохранено: " + stats.errors().size());
        stats.errors().forEach(error -> System.out.println("  " + error));
    }

    static ImportStats importFile(Path file, int errorLimit, int displayLimit) throws IOException {
        long linesRead = 0;
        long accepted = 0;
        long rejected = 0;
        boolean cancelled = false;
        List<String> errors = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                linesRead++;
                String error = validate(line);
                if (error == null) {
                    accepted++;
                    continue;
                }
                rejected++;
                if (errors.size() < displayLimit) {
                    errors.add("строка " + linesRead + ": " + error);
                }
                if (rejected >= errorLimit) {
                    cancelled = true;
                    break;
                }
            }
        }
        return new ImportStats(linesRead, accepted, rejected, cancelled, List.copyOf(errors));
    }

    static String validate(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 3) {
            return "ожидалось 3 поля, найдено " + parts.length;
        }
        long studentId;
        try {
            studentId = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            return "идентификатор студента не число: \"" + parts[0] + "\"";
        }
        if (studentId <= 0) {
            return "идентификатор студента должен быть положительным: " + studentId;
        }
        if (!parts[1].matches("CS\\d{3}")) {
            return "некорректный код курса: \"" + parts[1] + "\"";
        }
        int progress;
        try {
            progress = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            return "прогресс не число: \"" + parts[2] + "\"";
        }
        if (progress < 0 || progress > 100) {
            return "прогресс вне диапазона 0..100: " + progress;
        }
        return null;
    }

    static void generate(Path file, int lines) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = 1; i <= lines; i++) {
                if (i % 3000 == 0) {
                    writer.write("повреждённая-строка-" + i);
                } else if (i % 7000 == 0) {
                    writer.write(i + "|XX1|50");
                } else {
                    int course = (i % 50) + 1;
                    int progress = i % 101;
                    writer.write(i + "|CS" + String.format("%03d", course) + "|" + progress);
                }
                writer.newLine();
            }
        }
    }

    record ImportStats(long linesRead, long accepted, long rejected, boolean cancelled, List<String> errors) {
    }
}
