package JavaW.Practice7;

import java.util.ArrayList;
import java.util.List;

public class Task3 {
    static final List<String> CLOSED = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("--- исключение в середине pipeline ---");
        TrackingResource reader = new TrackingResource("reader");
        TrackingResource writer = new TrackingResource("writer");
        try (reader; writer) {
            System.out.println("pipeline открыт: " + reader.name + ", " + writer.name);
            throw new IllegalStateException("сбой обработки между чтением и записью");
        } catch (IllegalStateException e) {
            System.out.println("поймано: " + e.getMessage());
        }
        System.out.println("reader.closed=" + reader.closed + ", writer.closed=" + writer.closed);
        System.out.println("порядок close: " + CLOSED + " (обратный порядку открытия)");

        CLOSED.clear();
        System.out.println("--- исключение в close второго ресурса ---");
        TrackingResource first = new TrackingResource("first");
        FailingResource second = new FailingResource("second");
        try (first; second) {
            throw new IllegalArgumentException("ошибка тела");
        } catch (IllegalArgumentException e) {
            System.out.println("основное исключение: " + e.getMessage());
            System.out.println("подавленных исключений: " + e.getSuppressed().length);
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("suppressed: " + suppressed.getMessage());
            }
        }
        System.out.println("first.closed=" + first.closed + ", second.closed=" + second.closed);
        System.out.println("порядок close: " + CLOSED);
    }

    static class TrackingResource implements AutoCloseable {
        final String name;
        boolean closed;

        TrackingResource(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            closed = true;
            CLOSED.add(name);
        }
    }

    static final class FailingResource extends TrackingResource {
        FailingResource(String name) {
            super(name);
        }

        @Override
        public void close() {
            super.close();
            throw new IllegalStateException("сбой close у " + name);
        }
    }
}
