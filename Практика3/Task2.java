package JavaW.Practice3;

public class Task2 {
    public static void main(String[] args) {
        System.out.println("Задача 2: Dynamic dispatch");
        NotificationSender baseEmail = new EmailSender();
        NotificationSender baseConsole = new ConsoleSender();
        baseEmail.send("msg1");
        baseConsole.send("msg1");
        System.out.println("--- через разные compile-time типы ---");
        EmailSender es = new EmailSender();
        ConsoleSender cs = new ConsoleSender();
        es.send("toEs");
        cs.send("toCs");
        System.out.println("--- overload + override ---");
        es.send("x", "y");
        cs.send("x", "y");
        System.out.println("Override: выбор по runtime-типу объекта. Overload: выбор по compile-time типам аргументов.");
    }

    static abstract class NotificationSender {
        void send(String msg) {
            System.out.println("NotificationSender.send: " + msg);
        }
    }

    static class EmailSender extends NotificationSender {
        @Override
        void send(String msg) {
            System.out.println("EmailSender.send: " + msg);
        }
        void send(String to, String msg) {
            System.out.println("EmailSender.send(to,msg): " + to + " -> " + msg);
        }
    }

    static class ConsoleSender extends NotificationSender {
        @Override
        void send(String msg) {
            System.out.println("ConsoleSender.send: " + msg);
        }
        void send(String prefix, String msg) {
            System.out.println("ConsoleSender.send(pref,msg): " + prefix + "|" + msg);
        }
    }
}
