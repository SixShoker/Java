package JavaW.Practice4;

public class Task9 {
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
            System.out.println("\n--- ИТОГ ---");
            System.out.println("Пройдено: " + passed + ", Провалено: " + failed);
        }
    }

    // Простейший класс для демонстрации «хрупких»/стабильных проверок
    static class CourseCode {
        private final String code;

        public CourseCode(String code) {
            if (code == null || code.isBlank()) {
                throw new IllegalArgumentException("код не может быть пустым");
            }
            this.code = code.toUpperCase().trim();
        }

        public String value() {
            return code;
        }

        @Override
        public String toString() {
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
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 9: Стабильные vs хрупкие проверки ===");
        System.out.println("Хрупкий тест полагается на побочные детали (toString, порядок, текущее время и т.п.).");
        System.out.println("Стабильный тест проверяет контракт: значения, поведение, исключения, equals/hashCode.\n");

        CourseCode cc = new CourseCode("math101");

        // Хрупкий пример (зависит от toString)
        TestKit.assertEquals("MATH101", cc.toString(), "ХРУПКИЙ: проверка через toString");

        // Стабильный пример (проверяем значение через геттер/equals)
        TestKit.assertEquals("MATH101", cc.value(), "СТАБИЛЬНЫЙ: проверка семантического значения");
        TestKit.assertTrue(cc.equals(new CourseCode("math101")), "СТАБИЛЬНЫЙ: equals по значению");
        TestKit.assertFalse(cc.equals(new CourseCode("cs101")), "СТАБИЛЬНЫЙ: equals различает значения");

        // Стабильная проверка граничных/ошибочных случаев
        TestKit.assertThrows(IllegalArgumentException.class, () -> new CourseCode(""), "СТАБИЛЬНЫЙ: пустой код -> исключение");
        TestKit.assertThrows(IllegalArgumentException.class, () -> new CourseCode(null), "СТАБИЛЬНЫЙ: null код -> исключение");

        // Ещё один стабильный пример - нормализация
        TestKit.assertEquals("CS101", new CourseCode(" cs101 ").value(), "СТАБИЛЬНЫЙ: нормализация (trim+upper)");

        TestKit.summary();
    }
}
