package JavaW.Practice10;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task3 {
    static final List<String> OK_IDS = List.of("JAVA-101", "SQL-220", "OOP-110");
    static final List<String> FAIL_IDS = List.of("JAVA-101", "BROKEN-404", "SQL-220");

    public static void main(String[] args) throws Exception {
        ExecutorService io = Executors.newFixedThreadPool(3, named("catalog"));
        try {
            CompletableFuture<List<Course>> ordered = ordered(OK_IDS, io);
            System.out.println("allOf с порядком: " + codes(ordered.join()));

            CompletableFuture<List<Course>> failFast = failFast(FAIL_IDS, io);
            try {
                failFast.join();
                throw new AssertionError("ожидалась ошибка fail-fast");
            } catch (CompletionException e) {
                System.out.println("fail-fast: " + message(e));
            }

            PartialResult partial = partial(FAIL_IDS, io).join();
            System.out.println("partial: загружено=" + codes(partial.courses())
                    + ", ошибки=" + partial.errors());
            System.out.println("исходный порядок сохранён; типизация CompletableFuture<Course> не потеряна");
        } finally {
            io.shutdown();
            if (!io.awaitTermination(5, TimeUnit.SECONDS)) {
                io.shutdownNow();
            }
        }
    }

    static CompletableFuture<List<Course>> ordered(List<String> ids, ExecutorService io) {
        List<CompletableFuture<Course>> futures = loadAll(ids, io);
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                .thenApply(ignored -> futures.stream().map(CompletableFuture::join).toList());
    }

    static CompletableFuture<List<Course>> failFast(List<String> ids, ExecutorService io) {
        List<CompletableFuture<Course>> futures = loadAll(ids, io);
        CompletableFuture<List<Course>> result = new CompletableFuture<>();
        for (CompletableFuture<Course> future : futures) {
            future.whenComplete((course, error) -> {
                if (error != null) {
                    result.completeExceptionally(error);
                }
            });
        }
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).whenComplete((ignored, error) -> {
            if (error == null) {
                result.complete(futures.stream().map(CompletableFuture::join).toList());
            }
        });
        return result;
    }

    static CompletableFuture<PartialResult> partial(List<String> ids, ExecutorService io) {
        List<CompletableFuture<Course>> futures = loadAll(ids, io);
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).handle((ignored, error) -> {
            List<Course> courses = new ArrayList<>();
            List<String> errors = new ArrayList<>();
            for (int i = 0; i < ids.size(); i++) {
                try {
                    courses.add(futures.get(i).join());
                } catch (CompletionException e) {
                    errors.add(ids.get(i) + ": " + message(e));
                }
            }
            return new PartialResult(List.copyOf(courses), List.copyOf(errors));
        });
    }

    static List<CompletableFuture<Course>> loadAll(List<String> ids, ExecutorService io) {
        return ids.stream()
                .map(id -> CompletableFuture.supplyAsync(() -> load(id), io))
                .toList();
    }

    static Course load(String id) {
        if (id.equals("BROKEN-404")) {
            throw new IllegalStateException("магазин курсов вернул ошибку");
        }
        return new Course(id, "Курс " + id);
    }

    static List<String> codes(List<Course> courses) {
        return courses.stream().map(Course::id).toList();
    }

    static String message(Throwable error) {
        Throwable cause = error;
        while (cause instanceof CompletionException && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }

    static ThreadFactory named(String prefix) {
        AtomicInteger number = new AtomicInteger();
        return runnable -> new Thread(runnable, prefix + "-" + number.incrementAndGet());
    }

    record Course(String id, String title) {
    }

    record PartialResult(List<Course> courses, List<String> errors) {
    }
}
