package JavaW.Practice4;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Task15 {
    static class TestKit {
        static int passed = 0;
        static int failed = 0;

        static void assertEquals(Object expected, Object actual, String name) {
            if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
                passed++;
                System.out.println("[OK] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name + " | expected=" + expected + ", actual=" + actual);
            }
        }

        static void assertTrue(boolean cond, String name) {
            if (cond) {
                passed++;
                System.out.println("[OK] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name + " | expected=true, actual=false");
            }
        }

        static void assertFalse(boolean cond, String name) {
            if (!cond) {
                passed++;
                System.out.println("[OK] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name + " | expected=false, actual=true");
            }
        }

        static <T extends Throwable> T assertThrows(Class<T> exClass, Runnable action, String name) {
            try {
                action.run();
                failed++;
                System.out.println("[FAIL] " + name + " | ожидалось исключение " + exClass.getSimpleName());
                return null;
            } catch (Throwable t) {
                if (exClass.isInstance(t)) {
                    passed++;
                    System.out.println("[OK] " + name + " | поймано " + t.getClass().getSimpleName());
                    return exClass.cast(t);
                } else {
                    failed++;
                    System.out.println("[FAIL] " + name + " | ожидалось " + exClass.getSimpleName() + ", поймано " + t.getClass().getSimpleName());
                    return null;
                }
            }
        }

        static void summary() {
            System.out.println("\n--- ИТОГ МИНИ-СЬЮИТЫ CourseHub ---");
            System.out.println("Пройдено проверок: " + passed + ", Провалено: " + failed);
            System.out.println("Всего: " + (passed + failed));
        }
    }

    // CourseHub доменные сущности/исключения для use-case демонстрации
    static class Course {
        private final String code;
        private final String title;
        private int capacity;
        private int enrolled;

        public Course(String code, String title, int capacity) {
            if (code == null || code.isBlank()) {
                throw new DomainValidationException("Код курса обязателен", "ERR_COURSE_CODE_EMPTY");
            }
            if (title == null || title.isBlank()) {
                throw new DomainValidationException("Название курса обязательно", "ERR_COURSE_TITLE_EMPTY");
            }
            if (capacity <= 0) {
                throw new DomainValidationException("Ёмкость курса должна быть > 0", "ERR_COURSE_CAPACITY_INVALID");
            }
            this.code = code;
            this.title = title;
            this.capacity = capacity;
            this.enrolled = 0;
        }

        public void enroll() {
            if (enrolled >= capacity) {
                throw new DomainValidationException("Курс переполнен", "ERR_COURSE_FULL");
            }
            enrolled++;
        }

        public String getCode() {
            return code;
        }

        public int getEnrolled() {
            return enrolled;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    // Domain validation (ожидаемые бизнес-ошибки)
    static class DomainValidationException extends RuntimeException {
        private final String errorCode;

        public DomainValidationException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
        }

        public DomainValidationException(String message, String errorCode, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
        }

        public String getErrorCode() {
            return errorCode;
        }
    }

    // Infrastructure error (обёртывание внешних сбоев)
    static class InfrastructureException extends IOException {
        private final String errorCode;

        public InfrastructureException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
        }

        public InfrastructureException(String message, String errorCode, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
        }

        public String getErrorCode() {
            return errorCode;
        }
    }

    // Programming error (некорректное использование API)
    static class ProgrammingError extends IllegalStateException {
        private final String errorCode;

        public ProgrammingError(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
        }

        public ProgrammingError(String message, String errorCode, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
        }

        public String getErrorCode() {
            return errorCode;
        }
    }

    // Имитация компонента с suppressed
    static class DataSource implements AutoCloseable {
        public void load() throws InfrastructureException {
            throw new InfrastructureException("Сбой чтения данных из хранилища", "ERR_DB_READ");
        }

        @Override
        public void close() throws IOException {
            throw new IOException("Ошибка закрытия соединения с БД");
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 15: Комплексный мини-сьют CourseHub (>= 20 проверок) ===");
        System.out.println("Проверки: domain validation, ожидаемые отказы, инфраструктурные ошибки, suppressed, стабильные error codes.\n");

        // 1-5: Domain validation - создание курса
        testDomainValidation();

        // 6-10: Enroll логика
        testEnrollLogic();

        // 11-15: Error codes и сообщения
        testErrorCodes();

        // 16-18: Infrastructure + cause
        testInfrastructure();

        // 19-20: Suppressed + edge cases
        testSuppressedAndEdges();

        TestKit.summary();
    }

    private static void testDomainValidation() {
        // 1
        DomainValidationException ex1 = TestKit.assertThrows(DomainValidationException.class,
                () -> new Course("", "T", 10), "DV1: пустой код -> исключение");
        if (ex1 != null) TestKit.assertEquals("ERR_COURSE_CODE_EMPTY", ex1.getErrorCode(), "DV1a: errorCode");
        // 2
        DomainValidationException ex2 = TestKit.assertThrows(DomainValidationException.class,
                () -> new Course(null, "T", 10), "DV2: null код -> исключение");
        if (ex2 != null) TestKit.assertEquals("ERR_COURSE_CODE_EMPTY", ex2.getErrorCode(), "DV2a: errorCode");
        // 3
        DomainValidationException ex3 = TestKit.assertThrows(DomainValidationException.class,
                () -> new Course("CS101", "", 10), "DV3: пустой заголовок -> исключение");
        if (ex3 != null) TestKit.assertEquals("ERR_COURSE_TITLE_EMPTY", ex3.getErrorCode(), "DV3a: errorCode");
        // 4
        DomainValidationException ex4 = TestKit.assertThrows(DomainValidationException.class,
                () -> new Course("CS101", null, 10), "DV4: null заголовок -> исключение");
        if (ex4 != null) TestKit.assertEquals("ERR_COURSE_TITLE_EMPTY", ex4.getErrorCode(), "DV4a: errorCode");
        // 5
        DomainValidationException ex5 = TestKit.assertThrows(DomainValidationException.class,
                () -> new Course("CS101", "T", 0), "DV5: capacity <= 0 -> исключение");
        if (ex5 != null) TestKit.assertEquals("ERR_COURSE_CAPACITY_INVALID", ex5.getErrorCode(), "DV5a: errorCode");
    }

    private static void testEnrollLogic() {
        // 6
        Course c = new Course("CS101", "Java", 2);
        c.enroll();
        TestKit.assertEquals(1, c.getEnrolled(), "EN1: после 1 записи enrolled==1");
        // 7
        c.enroll();
        TestKit.assertEquals(2, c.getEnrolled(), "EN2: после 2 записей enrolled==2");
        // 8
        DomainValidationException ex = TestKit.assertThrows(DomainValidationException.class, c::enroll, "EN3: переполнение -> исключение");
        if (ex != null) TestKit.assertEquals("ERR_COURSE_FULL", ex.getErrorCode(), "EN3a: errorCode");
        // 9
        TestKit.assertEquals(2, c.getEnrolled(), "EN4: enrolled не изменился после ошибки");
        // 10
        Course c2 = new Course("MATH101", "Math", 1);
        c2.enroll();
        TestKit.assertThrows(DomainValidationException.class, c2::enroll, "EN5: capacity==1, вторая попытка -> отказ");
    }

    private static void testErrorCodes() {
        // 11
        DomainValidationException dve = new DomainValidationException("msg", "CODE1");
        TestKit.assertEquals("CODE1", dve.getErrorCode(), "EC1: errorCode сохраняется");
        // 12
        TestKit.assertEquals("msg", dve.getMessage(), "EC2: message сохраняется");
        // 13
        IOException cause = new IOException("io");
        DomainValidationException dve2 = new DomainValidationException("msg2", "CODE2", cause);
        TestKit.assertEquals(cause, dve2.getCause(), "EC3: cause цепочка сохраняется");
        // 14
        TestKit.assertEquals("CODE2", dve2.getErrorCode(), "EC4: errorCode при наличии cause");
        // 15
        InfrastructureException ie = new InfrastructureException("infra", "ERR_INF", new RuntimeException("r"));
        TestKit.assertTrue(ie instanceof IOException, "EC5: InfrastructureException является IOException");
    }

    private static void testInfrastructure() {
        // 16
        InfrastructureException ie = new InfrastructureException("db fail", "ERR_DB");
        TestKit.assertEquals("ERR_DB", ie.getErrorCode(), "INF1: errorCode");
        // 17
        ProgrammingError pe = new ProgrammingError("prog err", "ERR_PROG");
        TestKit.assertTrue(pe instanceof IllegalStateException, "INF2: ProgrammingError является IllegalStateException");
        TestKit.assertEquals("ERR_PROG", pe.getErrorCode(), "INF3: errorCode");
        // 18
        ProgrammingError pe2 = new ProgrammingError("p", "ERR_P", ie);
        TestKit.assertEquals(ie, pe2.getCause(), "INF4: cause проброшен");
    }

    private static void testSuppressedAndEdges() {
        // 19: suppressed exceptions при try-with-resources
        try (DataSource ds = new DataSource()) {
            ds.load();
        } catch (Exception e) {
            TestKit.assertTrue(e instanceof InfrastructureException, "SUP1: основное исключение - InfrastructureException");
            TestKit.assertEquals(1, e.getSuppressed().length, "SUP2: есть 1 suppressed");
            if (e.getSuppressed().length > 0) {
                TestKit.assertTrue(e.getSuppressed()[0] instanceof IOException, "SUP3: suppressed - IOException");
            }
        }

        // 20: граничные случаи валидации
        Course shortCode = new Course("CS", "T", 5);
        TestKit.assertEquals("CS", shortCode.getCode(), "EDGE1: короткий код (формально валиден в простой модели)");
        Course c = new Course("A123", "X", 1000000);
        TestKit.assertEquals("A123", c.getCode(), "EDGE2: большие capacity допустимы");
        TestKit.assertEquals(0, c.getEnrolled(), "EDGE3: начальное enrolled==0");
        TestKit.assertEquals(1000000, c.getCapacity(), "EDGE4: capacity сохранён");
    }
}
