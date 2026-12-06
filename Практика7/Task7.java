package JavaW.Practice7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Task7 {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task7");
        Path broken = dir.resolve("import-broken.txt");
        Files.writeString(broken, """
                CS101|Основы Java|40
                CS102|Алгоритмы|abc
                |Пустой код|30
                CS201|Коллекции|60
                CS202|Потоки|0
                """, StandardCharsets.UTF_8);

        ImportResult brokenResult = importCatalog(Files.readAllLines(broken, StandardCharsets.UTF_8));
        switch (brokenResult) {
            case ImportSuccess success -> System.out.println("опубликовано курсов: " + success.courses().size());
            case ImportRejected rejected -> {
                System.out.println("импорт отклонён целиком, опубликовано курсов: 0");
                System.out.println("ошибок: " + rejected.errors().size());
                for (ImportError error : rejected.errors()) {
                    System.out.println("строка " + error.line() + ": " + error.message());
                }
            }
        }

        Path good = dir.resolve("import-good.txt");
        Files.writeString(good, """
                CS101|Основы Java|40
                CS201|Коллекции|60
                """, StandardCharsets.UTF_8);
        ImportResult goodResult = importCatalog(Files.readAllLines(good, StandardCharsets.UTF_8));
        switch (goodResult) {
            case ImportSuccess success -> System.out.println("успешный импорт: " + success.courses());
            case ImportRejected rejected -> System.out.println("неожиданный отказ: " + rejected.errors());
        }
        System.out.println("контракт all-or-nothing зафиксирован sealed-типом ImportResult");
    }

    static ImportResult importCatalog(List<String> lines) {
        List<Course> courses = new ArrayList<>();
        List<ImportError> errors = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            String[] parts = line.split("\\|", -1);
            if (parts.length != 3) {
                errors.add(new ImportError(lineNumber, "ожидалось 3 поля, найдено " + parts.length));
                continue;
            }
            String code = parts[0].strip();
            String title = parts[1].strip();
            if (!code.matches("[A-Z]{2}\\d{3}")) {
                errors.add(new ImportError(lineNumber, "некорректный код курса: \"" + code + "\""));
                continue;
            }
            if (title.isBlank()) {
                errors.add(new ImportError(lineNumber, "пустое название"));
                continue;
            }
            int hours;
            try {
                hours = Integer.parseInt(parts[2].strip());
            } catch (NumberFormatException e) {
                errors.add(new ImportError(lineNumber, "часы не число: \"" + parts[2] + "\""));
                continue;
            }
            if (hours < 1 || hours > 200) {
                errors.add(new ImportError(lineNumber, "часы вне диапазона 1..200: " + hours));
                continue;
            }
            courses.add(new Course(code, title, hours));
        }
        if (!errors.isEmpty()) {
            return new ImportRejected(List.copyOf(errors));
        }
        return new ImportSuccess(List.copyOf(courses));
    }

    sealed interface ImportResult permits ImportSuccess, ImportRejected {
    }

    record ImportSuccess(List<Course> courses) implements ImportResult {
    }

    record ImportRejected(List<ImportError> errors) implements ImportResult {
    }

    record ImportError(int line, String message) {
    }

    record Course(String code, String title, int hours) {
    }
}
