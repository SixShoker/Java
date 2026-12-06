package JavaW.Practice3;

public class Task4 {
    public static void main(String[] args) {
        System.out.println("Задача 4: Абстрактный базовый класс");
        NotificationSender email = new EmailSender();
        NotificationSender console = new ConsoleSender();
        email.send("test@example.com", "msg");
        console.send("admin", "msg");
        System.out.println("Общий алгоритм send(addr,msg) - final, точка расширения - doSend(addr,msg).");
    }

    interface NotificationSender {
        void send(String addr, String msg);
    }

    static abstract class AbstractNotificationSender implements NotificationSender {
        public final void send(String addr, String msg) {
            if (addr == null || addr.isBlank()) {
                System.out.println("INVALID_ADDR");
                return;
            }
            if (msg == null || msg.isBlank()) {
                System.out.println("INVALID_MSG");
                return;
            }
            doSend(addr, msg);
        }
        protected abstract void doSend(String addr, String msg);
    }

    static class EmailSender extends AbstractNotificationSender {
        @Override
        protected void doSend(String addr, String msg) {
            System.out.println("EMAIL -> " + addr + ": " + msg);
        }
    }

    static class ConsoleSender extends AbstractNotificationSender {
        @Override
        protected void doSend(String addr, String msg) {
            System.out.println("CONSOLE[" + addr + "]: " + msg);
        }
    }
}
