package JavaW.Practice3;

public class Task7 {
    public static void main(String[] args) {
        System.out.println("Задача 7: Композиция вместо наследования");
        NotificationSender base = new ConsoleSender();
        NotificationSender logged1 = new LoggingDecorator(base);
        NotificationSender metrics1 = new MetricsDecorator(logged1);
        metrics1.send("user", "msg");
        System.out.println("--- другой порядок ---");
        NotificationSender metrics2 = new MetricsDecorator(base);
        NotificationSender logged2 = new LoggingDecorator(metrics2);
        logged2.send("user", "msg2");
        System.out.println("Разница: порядок декораторов меняет, что логируется/считается (внешний оборачивает внутренний).");
    }

    interface NotificationSender {
        void send(String addr, String msg);
    }

    static class ConsoleSender implements NotificationSender {
        @Override
        public void send(String addr, String msg) {
            System.out.println("SEND:" + addr + ":" + msg);
        }
    }

    static abstract class Decorator implements NotificationSender {
        protected final NotificationSender wrap;
        Decorator(NotificationSender wrap) { this.wrap = wrap; }
    }

    static class LoggingDecorator extends Decorator {
        LoggingDecorator(NotificationSender wrap) { super(wrap); }
        @Override
        public void send(String addr, String msg) {
            System.out.println("[LOG] " + addr);
            wrap.send(addr, msg);
        }
    }

    static class MetricsDecorator extends Decorator {
        private int count;
        MetricsDecorator(NotificationSender wrap) { super(wrap); }
        @Override
        public void send(String addr, String msg) {
            count++;
            System.out.println("[METRICS] " + count);
            wrap.send(addr, msg);
        }
    }
}
