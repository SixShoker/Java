package JavaW.Practice4;

import java.io.IOException;

public class Task6 {
    public static void main(String[] args) {
        System.out.println("=== Задание 6: Обёртывание исключений. Cause и сохранение цепочки ===");

        System.out.println("\n1) Парсим корректное значение");
        try {
            String courseId = parseCourseId("101");
            System.out.println("Успешно: courseId=" + courseId);
        } catch (CourseImportException e) {
            e.printStackTrace();
        }

        System.out.println("\n2) Некорректный формат (NumberFormatException -> обёрнут в CourseImportException)");
        try {
            String courseId = parseCourseId("abc");
            System.out.println("Успешно: courseId=" + courseId);
        } catch (CourseImportException e) {
            System.out.println("Поймано: " + e);
            System.out.println("Причина (cause): " + e.getCause());
            e.printStackTrace(System.out);
        }

        System.out.println("\n3) Пустое значение");
        try {
            String courseId = parseCourseId("  ");
            System.out.println("Успешно: courseId=" + courseId);
        } catch (CourseImportException e) {
            System.out.println("Поймано: " + e);
            if (e.getCause() != null) {
                System.out.println("cause: " + e.getCause());
            }
        }

        System.out.println("\n4) Демонстрация: не ловим Exception напрямую без причины (обёртываем)");
        try {
            doImport("bad");
        } catch (CourseImportException e) {
            System.out.println("doImport упал: " + e);
        }
    }

    private static String parseCourseId(String raw) throws CourseImportException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new CourseImportException("Пустой или null идентификатор курса", null);
        }
        try {
            Integer.parseInt(raw.trim());
            return raw.trim();
        } catch (NumberFormatException ex) {
            // Обёртываем низкоуровневое исключение в доменное
            throw new CourseImportException("Некорректный числовой формат courseId: " + raw, ex);
        }
    }

    private static void doImport(String raw) throws CourseImportException {
        try {
            parseCourseId(raw);
        } catch (CourseImportException e) {
            // Можно добавить контекст и пробросить дальше (цепочка сохранена)
            throw e;
        }
    }
}

class CourseImportException extends IOException {
    public CourseImportException(String message) {
        super(message);
    }

    public CourseImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
