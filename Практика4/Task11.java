package JavaW.Practice4;

import java.util.concurrent.Callable;

public class Task11 {
    static class TestKit {
        static int passed = 0;
        static int failed = 0;

        static <T extends Throwable> T assertThrows(Class<T> exClass, ThrowingRunnable action, String name) {
            try {
                action.run();
                failed++;
                System.out.println("[FAIL] " + name + " | ожидалось исключение " + exClass.getSimpleName());
                return null;
            } catch (Throwable t) {
                if (exClass.isInstance(t)) {
                    passed++;
                    System.out.println("[OK] " + name + " | поймано " + t.getClass().getSimpleName() + " : " + t.getMessage());
                    return exClass.cast(t);
                } else {
                    failed++;
                    System.out.println("[FAIL] " + name + " | ожидалось " + exClass.getSimpleName() + ", поймано " + t.getClass().getSimpleName());
                    return null;
                }
            }
        }

        @FunctionalInterface
        interface ThrowingRunnable {
            void run() throws Exception;
        }

        static <T extends Throwable> T assertThrows(Class<T> exClass, Callable<?> action, String name) {
            try {
                action.call();
                failed++;
                System.out.println("[FAIL] " + name + " | ожидалось исключение " + exClass.getSimpleName());
                return null;
            } catch (Throwable t) {
                if (exClass.isInstance(t)) {
                    passed++;
                    System.out.println("[OK] " + name + " | поймано " + t.getClass().getSimpleName() + " : " + t.getMessage());
                    return exClass.cast(t);
                } else {
                    failed++;
                    System.out.println("[FAIL] " + name + " | ожидалось " + exClass.getSimpleName() + ", поймано " + t.getClass().getSimpleName());
                    return null;
                }
            }
        }

        static void summary() {
            System.out.println("\n--- ИТОГ ---");
            System.out.println("Пройдено: " + passed + ", Провалено: " + failed);
        }
    }

    // Бизнес-сервис с методами, бросающими исключения
    static class EnrollmentRejectedException extends Exception {
        private final String studentId;
        private final String courseId;
        private final String reasonCode;

        public EnrollmentRejectedException(String studentId, String courseId, String reasonCode) {
            super("Зачисление отклонено");
            this.studentId = studentId;
            this.courseId = courseId;
            this.reasonCode = reasonCode;
        }

        public String getStudentId() {
            return studentId;
        }

        public String getCourseId() {
            return courseId;
        }

        public String getReasonCode() {
            return reasonCode;
        }
    }

    static class EnrollmentService {
        public void enroll(String studentId, String courseId) throws EnrollmentRejectedException {
            if (studentId == null || studentId.isBlank()) {
                throw new IllegalArgumentException("studentId не может быть пустым");
            }
            if (courseId == null || courseId.isBlank()) {
                throw new IllegalArgumentException("courseId не может быть пустым");
            }
            if ("FULL".equals(courseId)) {
                throw new EnrollmentRejectedException(studentId, courseId, "CAPACITY_FULL");
            }
            if ("BLOCKED".equals(courseId)) {
                throw new IllegalStateException("Курс заблокирован для записи");
            }
            // успех - ничего не делаем
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 11: assertThrows и проверка типов исключений ===");
        System.out.println("В JUnit: assertThrows(Expected.class, () -> ...).");
        System.out.println("Здесь - самописный аналог с Runnable/Callable.\n");

        EnrollmentService svc = new EnrollmentService();

        // Проверяем checked исключение
        TestKit.assertThrows(EnrollmentRejectedException.class, () -> svc.enroll("S1", "FULL"),
                "enroll(S1,FULL) -> EnrollmentRejectedException");

        // Проверяем unchecked: IllegalArgumentException
        TestKit.assertThrows(IllegalArgumentException.class, () -> svc.enroll(null, "CS101"),
                "enroll(null,CS101) -> IllegalArgumentException");
        TestKit.assertThrows(IllegalArgumentException.class, () -> svc.enroll("S1", ""),
                "enroll(S1,'') -> IllegalArgumentException");

        // Проверяем unchecked: IllegalStateException
        TestKit.assertThrows(IllegalStateException.class, () -> svc.enroll("S1", "BLOCKED"),
                "enroll(S1,BLOCKED) -> IllegalStateException");

        // Успешный случай - исключение НЕ должно бросаться
        try {
            svc.enroll("S1", "CS101");
            System.out.println("[OK] enroll(S1,CS101) - исключение не возникло (успешный кейс)");
            TestKit.passed++;
        } catch (Exception e) {
            System.out.println("[FAIL] enroll(S1,CS101) - не ожидали исключение: " + e);
            TestKit.failed++;
        }

        TestKit.summary();
    }
}
