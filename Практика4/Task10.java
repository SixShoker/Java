package JavaW.Practice4;

public class Task10 {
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
            System.out.println("\n--- ИТОГ ---");
            System.out.println("Пройдено: " + passed + ", Провалено: " + failed);
        }
    }

    // Модель как в примерах Практики 5
    static class CourseCode {
        private final String code;

        public CourseCode(String code) {
            if (code == null || code.isBlank()) {
                throw new IllegalArgumentException("код не может быть пустым");
            }
            String c = code.trim().toUpperCase();
            if (!c.matches("[A-Z]{2,4}\\d{3}")) {
                throw new IllegalArgumentException("Неверный формат кода курса: " + c);
            }
            this.code = c;
        }

        public String value() {
            return code;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CourseCode)) return false;
            CourseCode that = (CourseCode) o;
            return code.equals(that.code);
        }

        @Override
        public int hashCode() {
            return code.hashCode();
        }

        @Override
        public String toString() {
            return code;
        }
    }

    // Параметризованные тесты в консольном виде (аналоги @ParameterizedTest + @CsvSource/@MethodSource)
    public static void main(String[] args) {
        System.out.println("=== Задание 10: Параметризованные проверки CourseCode ===");
        System.out.println("В Maven/JUnit: @ParameterizedTest, @CsvSource, @MethodSource, понятные displayName.");
        System.out.println("Здесь: ручной прогон наборов с читаемыми именами проверок.\n");

        // Валидные кейсы
        runValid("MATH101");
        runValid("CS201");
        runValid("BIO301");
        runValid("mat102"); // нормализация
        runValid(" CS103 ");

        // Невалидные кейсы
        runInvalid("", "пустая строка");
        runInvalid("   ", "только пробелы");
        runInvalid(null, "null");
        runInvalid("MATH", "слишком короткий номер");
        runInvalid("MATH10", "мало цифр");
        runInvalid("123101", "нет букв в начале");
        runInvalid("MATH101A", "лишние символы");
        runInvalid("MA12345", "много цифр");
        runInvalid("ABCD1234", "много букв");

        TestKit.summary();
    }

    private static void runValid(String input) {
        try {
            CourseCode cc = new CourseCode(input);
            TestKit.assertEquals(normalizeExpected(input), cc.value(),
                    "валидный: '" + input + "' -> " + cc.value());
        } catch (Exception e) {
            TestKit.failed++;
            System.out.println("[FAIL] валидный: '" + input + "' | неожиданное исключение: " + e);
        }
    }

    private static void runInvalid(String input, String reason) {
        TestKit.assertThrows(IllegalArgumentException.class, () -> new CourseCode(input),
                "невалидный: " + reason + " ('" + input + "')");
    }

    private static String normalizeExpected(String input) {
        if (input == null) return null;
        return input.trim().toUpperCase();
    }
}
