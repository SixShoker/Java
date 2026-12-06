package JavaW.Practice3;

public class Task13 {
    public static void main(String[] args) {
        System.out.println("Задача 13: Удаление type code");
        Notifier n1 = NotifierFactory.of("EMAIL");
        Notifier n2 = NotifierFactory.of("CONSOLE");
        n1.send("a", "m");
        n2.send("b", "m");
        System.out.println("Type code заменён полиморфизмом (интерфейс).");
        System.out.println("Граница: если поведение меняется по типу и типов немного фиксированных - интерфейс/enum+полиморфизм; если конфигурация динамическая - стратегия.");
    }

    interface Notifier {
        void send(String to, String msg);
    }

    static class EmailNotifier implements Notifier {
        @Override
        public void send(String to, String msg) {
            System.out.println("EMAIL:" + to + ":" + msg);
        }
    }

    static class ConsoleNotifier implements Notifier {
        @Override
        public void send(String to, String msg) {
            System.out.println("CONSOLE:" + to + ":" + msg);
        }
    }

    static class NotifierFactory {
        static Notifier of(String type) {
            if ("EMAIL".equalsIgnoreCase(type)) return new EmailNotifier();
            if ("CONSOLE".equalsIgnoreCase(type)) return new ConsoleNotifier();
            return new ConsoleNotifier();
        }
    }
}
