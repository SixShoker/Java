package JavaW.Practice4;

import java.util.Optional;

public class Task7 {
    public static void main(String[] args) {
        System.out.println("=== Задание 7: Optional, result-контейнер, checked/unchecked - выбор подхода ===");

        System.out.println("\n1) findCourse с Optional (значение может отсутствовать)");
        Optional<String> c1 = findCourse("MATH101");
        System.out.println("findCourse(MATH101): " + c1.orElse("не найдено"));
        System.out.println("findCourse(UNKNOWN): " + findCourse("UNKNOWN").orElse("не найдено"));

        System.out.println("\n2) parseCourse - валидация: бросаем unchecked при программной ошибке");
        try {
            parseCourse("CS101");
            System.out.println("parseCourse(CS101): OK");
        } catch (Exception e) {
            System.out.println("ERR: " + e);
        }
        try {
            parseCourse(null);
        } catch (IllegalArgumentException e) {
            System.out.println("parseCourse(null): " + e);
        }

        System.out.println("\n3) enroll - бизнес-операция: используем checked exception (ожидаемый отказ)");
        try {
            enroll("S1", "FULL_COURSE");
        } catch (EnrollmentRejectedException e) {
            System.out.println("enroll отказ: " + e);
        }
        try {
            enroll("S2", "OK");
            System.out.println("enroll(S2,OK): зачислен");
        } catch (EnrollmentRejectedException e) {
            System.out.println("enroll отказ: " + e);
        }

        System.out.println("\n4) calculatePrice - доменный результат через Result-контейнер");
        Result<Double> r1 = calculatePrice("STD", 10);
        System.out.println("calculatePrice(STD,10): " + (r1.isSuccess() ? "OK=" + r1.value() : "ERR=" + r1.error()));
        Result<Double> r2 = calculatePrice("VIP", 0);
        System.out.println("calculatePrice(VIP,0): " + (r2.isSuccess() ? "OK=" + r2.value() : "ERR=" + r2.error()));
        try {
            r1.value();
            r2.error();
        } catch (Exception e) {
            System.out.println("корректное поведение Result: " + e);
        }
    }

    // Optional - отсутствие значения не исключение
    private static Optional<String> findCourse(String id) {
        if ("UNKNOWN".equals(id)) {
            return Optional.empty();
        }
        return Optional.of("Course:" + id);
    }

    // Unchecked - нарушение контракта/программная ошибка
    private static String parseCourse(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Код курса не может быть пустым");
        }
        return code.trim().toUpperCase();
    }

    // Checked - ожидаемый бизнес-отказ
    private static void enroll(String studentId, String courseId) throws EnrollmentRejectedException {
        if ("FULL_COURSE".equals(courseId)) {
            throw new EnrollmentRejectedException(studentId, courseId, "CAPACITY_FULL");
        }
    }

    // Result-контейнер - явный успех/ошибка без исключения
    private static Result<Double> calculatePrice(String tariff, int hours) {
        if (hours <= 0) {
            return Result.fail("Количество часов должно быть > 0");
        }
        double base = "VIP".equals(tariff) ? 1500.0 : 1000.0;
        return Result.ok(base * hours);
    }
}

// Минимальный Result-контейнер для демонстрации
final class Result<T> {
    private final boolean success;
    private final T value;
    private final String error;

    private Result(boolean success, T value, String error) {
        this.success = success;
        this.value = value;
        this.error = error;
    }

    public static <T> Result<T> ok(T value) {
        if (value == null) {
            throw new IllegalArgumentException("value не должен быть null для успешного результата");
        }
        return new Result<>(true, value, null);
    }

    public static <T> Result<T> fail(String error) {
        if (error == null || error.isBlank()) {
            throw new IllegalArgumentException("error не должен быть пустым для неуспешного результата");
        }
        return new Result<>(false, null, error);
    }

    public boolean isSuccess() {
        return success;
    }

    public T value() {
        if (!success) {
            throw new IllegalStateException("Нельзя получить value из неуспешного результата");
        }
        return value;
    }

    public String error() {
        if (success) {
            throw new IllegalStateException("Нельзя получить error из успешного результата");
        }
        return error;
    }

    public T orElseThrow() {
        if (!success) {
            throw new IllegalStateException("Ошибка результата: " + error);
        }
        return value;
    }
}
