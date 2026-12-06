package JavaW.Practice4;

public class Task5 {
    public static void main(String[] args) {
        System.out.println("=== Задание 5: Try-with-resources. AutoCloseable и suppressed exceptions ===");

        System.out.println("\n1) Успешный сценарий (open/use/close)");
        try (LoggingResource res = new LoggingResource("res1")) {
            res.use("данные");
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("\n2) Исключение в методе use(), close() проходит успешно");
        try (LoggingResource res = new LoggingResource("res2")) {
            res.useWithException();
        } catch (Exception e) {
            System.out.println("Поймано основное исключение: " + e);
            System.out.println("Количество suppressed: " + e.getSuppressed().length);
            for (Throwable t : e.getSuppressed()) {
                System.out.println("  Suppressed: " + t);
            }
        }

        System.out.println("\n3) Исключение и в use(), и в close() -> основное (use), close даёт suppressed");
        try (BadCloseResource res = new BadCloseResource("bad1")) {
            res.useWithException();
        } catch (Exception e) {
            System.out.println("Поймано основное исключение: " + e);
            System.out.println("Количество suppressed: " + e.getSuppressed().length);
            for (Throwable t : e.getSuppressed()) {
                System.out.println("  Suppressed: " + t);
            }
            e.printStackTrace(System.out);
        }

        System.out.println("\n4) Исключение только в close() (use успешен)");
        try (BadCloseResource res = new BadCloseResource("bad2")) {
            res.use("ok");
        } catch (Exception e) {
            System.out.println("Поймано исключение: " + e);
            System.out.println("Suppressed: " + e.getSuppressed().length);
        }
    }

    static class LoggingResource implements AutoCloseable {
        private final String name;
        private boolean closed = false;

        public LoggingResource(String name) {
            this.name = name;
            System.out.println("[" + name + "] open()");
        }

        public void use(String data) {
            System.out.println("[" + name + "] use(" + data + ")");
        }

        public void useWithException() {
            System.out.println("[" + name + "] useWithException()");
            throw new RuntimeException("Исключение в use() у " + name);
        }

        @Override
        public void close() {
            if (!closed) {
                closed = true;
                System.out.println("[" + name + "] close()");
            }
        }
    }

    static class BadCloseResource implements AutoCloseable {
        private final String name;
        private boolean closed = false;

        public BadCloseResource(String name) {
            this.name = name;
            System.out.println("[" + name + "] open()");
        }

        public void use(String data) {
            System.out.println("[" + name + "] use(" + data + ")");
        }

        public void useWithException() {
            System.out.println("[" + name + "] useWithException()");
            throw new RuntimeException("Исключение в use() у " + name);
        }

        @Override
        public void close() {
            if (!closed) {
                closed = true;
                System.out.println("[" + name + "] close() БРОСАЕТ");
                throw new RuntimeException("Исключение в close() у " + name);
            }
        }
    }
}
