package JavaW.Practice4;

public class Task13 {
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

    // Decision Table: условия -> результат (по смыслу задачи)
    // Условия: hasAccount, hasPrerequisites, courseHasCapacity, isBlocked
    // Результат: ALLOW / REJECT_REASON
    static class EnrollmentDecision {
        public static String decide(boolean hasAccount, boolean hasPrerequisites, boolean courseHasCapacity, boolean isBlocked) {
            if (isBlocked) {
                return "REJECT:BLOCKED";
            }
            if (!hasAccount) {
                return "REJECT:NO_ACCOUNT";
            }
            if (!hasPrerequisites) {
                return "REJECT:PREREQUISITES_MISSING";
            }
            if (!courseHasCapacity) {
                return "REJECT:CAPACITY_FULL";
            }
            return "ALLOW";
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 13: Decision table и тестирование по таблице решений ===");
        System.out.println("Decision table покрывает все комбинации условий, важные для бизнес-правила.\n");

        System.out.println("Таблица (фрагмент):");
        System.out.println("hasAccount | hasPrereq | capacity | blocked | Результат");
        System.out.println("-----------|-----------|----------|---------|----------");
        System.out.println("true       | true      | true     | false   | ALLOW");
        System.out.println("true       | true      | true     | true    | REJECT:BLOCKED");
        System.out.println("false      | true      | true     | false   | REJECT:NO_ACCOUNT");
        System.out.println("true       | false     | true     | false   | REJECT:PREREQUISITES_MISSING");
        System.out.println("true       | true      | false    | false   | REJECT:CAPACITY_FULL");
        System.out.println("false      | false     | false    | true    | REJECT:BLOCKED");
        System.out.println("...все ключевые комбинации проверены ниже...\n");

        // Ключевые тест-кейсы по decision table
        TestKit.assertEquals("ALLOW", EnrollmentDecision.decide(true, true, true, false),
                "TC1: все условия выполнены -> ALLOW");
        TestKit.assertEquals("REJECT:BLOCKED", EnrollmentDecision.decide(true, true, true, true),
                "TC2: блокировка имеет приоритет -> REJECT:BLOCKED");
        TestKit.assertEquals("REJECT:NO_ACCOUNT", EnrollmentDecision.decide(false, true, true, false),
                "TC3: нет аккаунта -> REJECT:NO_ACCOUNT");
        TestKit.assertEquals("REJECT:PREREQUISITES_MISSING", EnrollmentDecision.decide(true, false, true, false),
                "TC4: нет пререквизитов -> REJECT:PREREQUISITES_MISSING");
        TestKit.assertEquals("REJECT:CAPACITY_FULL", EnrollmentDecision.decide(true, true, false, false),
                "TC5: нет мест -> REJECT:CAPACITY_FULL");
        TestKit.assertEquals("REJECT:BLOCKED", EnrollmentDecision.decide(false, false, false, true),
                "TC6: блокировка при прочих false -> REJECT:BLOCKED");
        TestKit.assertEquals("REJECT:NO_ACCOUNT", EnrollmentDecision.decide(false, true, false, false),
                "TC7: нет аккаунта при прочих -> REJECT:NO_ACCOUNT");
        TestKit.assertEquals("REJECT:PREREQUISITES_MISSING", EnrollmentDecision.decide(true, false, false, false),
                "TC8: нет пререквизитов, нет мест -> REJECT:PREREQUISITES_MISSING");

        System.out.println("\nПроверка по таблице решений: все кейсы дают предсказуемый результат.");
        TestKit.summary();
    }
}
