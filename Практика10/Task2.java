package JavaW.Practice10;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task2 {
    public static void main(String[] args) throws Exception {
        ExecutorService io = Executors.newFixedThreadPool(2, named("course-io"));
        ExecutorService format = Executors.newFixedThreadPool(2, named("course-format"));
        try {
            CompletableFuture<Void> chain = CompletableFuture
                    .supplyAsync(() -> loadCard("JAVA-101"), io)
                    .thenApply(Task2::format)
                    .thenAcceptAsync(text -> System.out.println("thenAccept: поток="
                            + Thread.currentThread().getName() + ", executor=course-format, карточка=" + text), format);
            chain.join();

            CompletableFuture<User> user = CompletableFuture.supplyAsync(() -> loadUser("ST-42"), io);
            CompletableFuture<CompletableFuture<List<Enrollment>>> nested = user.thenApply(value ->
                    CompletableFuture.supplyAsync(() -> loadEnrollments(value.id()), io));
            CompletableFuture<List<Enrollment>> flat = user.thenCompose(value ->
                    CompletableFuture.supplyAsync(() -> loadEnrollments(value.id()), io));

            System.out.println("thenApply: тип=" + nested.getClass().getSimpleName()
                    + " -> CompletableFuture<CompletableFuture<List<Enrollment>>>");
            System.out.println("thenCompose: тип=" + flat.getClass().getSimpleName()
                    + " -> CompletableFuture<List<Enrollment>>, записей=" + flat.join().size());
            nested.join();
        } finally {
            shutdown(io, "course-io");
            shutdown(format, "course-format");
        }
    }

    static CourseCard loadCard(String code) {
        System.out.println("supplyAsync: поток=" + Thread.currentThread().getName()
                + ", executor=course-io");
        return new CourseCard(code, "Основы Java", 32);
    }

    static String format(CourseCard card) {
        System.out.println("thenApply: поток=" + Thread.currentThread().getName()
                + ", executor=по умолчанию (поток завершения)");
        return card.code() + " | " + card.title() + " | " + card.duration() + " ч";
    }

    static User loadUser(String id) {
        return new User(id, "Студент");
    }

    static List<Enrollment> loadEnrollments(String userId) {
        System.out.println("загрузка записей: поток=" + Thread.currentThread().getName()
                + ", executor=course-io, пользователь=" + userId);
        return List.of(
                new Enrollment("JAVA-101", userId),
                new Enrollment("SQL-220", userId));
    }

    static ThreadFactory named(String prefix) {
        AtomicInteger number = new AtomicInteger();
        return runnable -> new Thread(runnable, prefix + "-" + number.incrementAndGet());
    }

    static void shutdown(ExecutorService executor, String name) throws InterruptedException {
        executor.shutdown();
        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
        System.out.println("executor закрыт: " + name);
    }

    record CourseCard(String code, String title, int duration) {
    }

    record User(String id, String name) {
    }

    record Enrollment(String courseCode, String studentId) {
    }
}
