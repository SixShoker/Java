package JavaW.Practice4;

public class Task12 {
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

        static void summary() {
            System.out.println("\n--- ИТОГ ---");
            System.out.println("Пройдено: " + passed + ", Провалено: " + failed);
        }
    }

    // УСТАРЕВШИЙ (ХРУПКИЙ) вариант - использует изменяемое статическое состояние
    static class FragileCounter {
        private static int count = 0;

        public static void increment() {
            count++;
        }

        public static int getCount() {
            return count;
        }

        public static void reset() {
            count = 0;
        }

        @Override
        public String toString() {
            return "FragileCounter{count=" + count + "}";
        }
    }

    // ИСПРАВЛЕННЫЙ (СТАБИЛЬНЫЙ) вариант - явное состояние, без static-поля, влияющего между тестами
    static class StableCounter {
        private int count;

        public StableCounter() {
            this.count = 0;
        }

        public StableCounter(int initial) {
            if (initial < 0) {
                throw new IllegalArgumentException("initial не может быть отрицательным");
            }
            this.count = initial;
        }

        public void increment() {
            count++;
        }

        public void increment(int n) {
            if (n <= 0) {
                throw new IllegalArgumentException("n должно быть > 0");
            }
            count += n;
        }

        public int getCount() {
            return count;
        }

        @Override
        public String toString() {
            return "StableCounter{count=" + count + "}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof StableCounter)) return false;
            StableCounter that = (StableCounter) o;
            return count == that.count;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(count);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 12: Хрупкие тесты vs стабильные (явное состояние) ===");
        System.out.println("Проблема хрупкого варианта: общее static-состояние между вызовами -> порядок тестов влияет на результат.\n");

        System.out.println("--- Хрупкий вариант (демонстрация проблемы) ---");
        FragileCounter.reset();
        FragileCounter.increment();
        TestKit.assertEquals(1, FragileCounter.getCount(), "fragile: после первого инкремента == 1");
        FragileCounter.increment();
        FragileCounter.increment();
        TestKit.assertEquals(3, FragileCounter.getCount(), "fragile: после трёх инкрементов == 3");
        System.out.println("Сейчас FragileCounter.count=" + FragileCounter.getCount() + " (загрязнено предыдущим тестом)");

        // Если бы мы не сбросили - следующий «тест» сломался бы
        FragileCounter.increment(); // теперь 4
        TestKit.assertEquals(4, FragileCounter.getCount(), "fragile: текущее значение зависит от истории");

        System.out.println("\n--- Исправленный стабильный вариант ---");
        // Каждый тест создаёт новый экземпляр с явным начальным состоянием
        StableCounter c1 = new StableCounter();
        c1.increment();
        TestKit.assertEquals(1, c1.getCount(), "stable: новый экземпляр -> предсказуемо == 1");

        StableCounter c2 = new StableCounter();
        c2.increment();
        c2.increment(2);
        TestKit.assertEquals(3, c2.getCount(), "stable: новый экземпляр независим от c1");

        StableCounter c3 = new StableCounter(10);
        c3.increment();
        TestKit.assertEquals(11, c3.getCount(), "stable: можно задать начальное состояние явно");

        // Стабильная проверка через equals
        TestKit.assertEquals(new StableCounter(5), counterWith(5), "stable: equals по состоянию");

        System.out.println("\nСтабильный тест не зависит от порядка запуска и не требует глобального reset().");

        TestKit.summary();
    }

    private static StableCounter counterWith(int n) {
        StableCounter c = new StableCounter();
        for (int i = 0; i < n; i++) c.increment();
        return c;
    }
}
