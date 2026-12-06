package JavaW.Practice4;

public class Task8 {
    // Мини-assert-фреймворк для консольного эквивалента JUnit (Maven/JUnit нет)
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
            System.out.println("Всего: " + (passed + failed));
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 8: Базовый тест по AAA (Arrange-Act-Assert) ===");
        System.out.println("Примечание: в Maven-проекте эти проверки - обычные JUnit Jupiter тесты (@Test),");
        System.out.println("здесь - их консольный эквивалент из-за отсутствия Maven.\n");

        // Тест 1: успешное добавление часов
        // Arrange
        Course course = new Course("MATH", "Математика", 10);
        // Act
        course.completeHours(5);
        // Assert
        TestKit.assertEquals(15, course.getCompletedHours(), "after completeHours(5) completedHours==15");

        // Тест 2: нельзя добавить отрицательные часы
        Course course2 = new Course("CS", "CS", 0);
        TestKit.assertThrows(IllegalArgumentException.class, () -> course2.completeHours(-1),
                "completeHours(-1) выбрасывает IllegalArgumentException");

        // Тест 3: граничное условие 0
        course = new Course("PH", "Physics", 2);
        course.completeHours(0);
        TestKit.assertEquals(2, course.getCompletedHours(), "completeHours(0) не меняет значение");

        // Тест 4: добавление больших значений
        course = new Course("BIO", "Bio", 90);
        course.completeHours(10);
        TestKit.assertEquals(100, course.getCompletedHours(), "completeHours(10) доводит до 100");

        TestKit.summary();
    }
}

class Course {
    private final String code;
    private final String title;
    private int completedHours;

    public Course(String code, String title, int completedHours) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code не может быть пустым");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title не может быть пустым");
        }
        if (completedHours < 0) {
            throw new IllegalArgumentException("completedHours не может быть отрицательным");
        }
        this.code = code;
        this.title = title;
        this.completedHours = completedHours;
    }

    public void completeHours(int hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("hours не может быть отрицательным");
        }
        completedHours += hours;
    }

    public int getCompletedHours() {
        return completedHours;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }
}
