package JavaW.Practice10;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Task6 {
    static final long BUDGET_MS = 200;

    public static void main(String[] args) throws Exception {
        AtomicInteger number = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(3, named("deadline", number));
        CountDownLatch slowDone = new CountDownLatch(1);
        AtomicBoolean interrupted = new AtomicBoolean();
        try {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(BUDGET_MS);
            Future<String> profile = pool.submit(() -> "profile");
            Future<List<Enrollment>> enrollments = pool.submit(() -> List.of(
                    new Enrollment("JAVA-101"), new Enrollment("SQL-220")));
            Future<String> payments = pool.submit(() -> {
                try {
                    new CountDownLatch(1).await();
                    return "payments";
                } catch (InterruptedException e) {
                    interrupted.set(true);
                    Thread.currentThread().interrupt();
                    return "payments не завершено";
                } finally {
                    slowDone.countDown();
                }
            });

            long left1 = remaining(deadline);
            System.out.printf(Locale.ROOT, "этап 1: осталось %.2f ms, профиль=%s%n",
                    left1 / 1_000_000.0, profile.get(left1, TimeUnit.NANOSECONDS));

            long left2 = remaining(deadline);
            List<Enrollment> list = enrollments.get(left2, TimeUnit.NANOSECONDS);
            System.out.printf(Locale.ROOT, "этап 2: осталось %.2f ms, записей=%d%n",
                    left2 / 1_000_000.0, list.size());

            long left3 = remaining(deadline);
            try {
                payments.get(left3, TimeUnit.NANOSECONDS);
                throw new AssertionError("ожидался timeout");
            } catch (TimeoutException e) {
                System.out.printf(Locale.ROOT, "этап 3: timeout после %.2f ms%n", left3 / 1_000_000.0);
                boolean cancelled = payments.cancel(true);
                if (!slowDone.await(2, TimeUnit.SECONDS)) {
                    throw new AssertionError("отменённая задача не завершилась");
                }
                try {
                    payments.get(1, TimeUnit.SECONDS);
                } catch (CancellationException expected) {
                    System.out.println("после cancel: CancellationException вместо результата");
                }
                System.out.println("cancel(true)=" + cancelled + ", прервано=" + interrupted.get()
                        + ", завершение подтверждено");
            }
            System.out.println("общий deadline истёк: ненужная работа отменена, ожидание завершено");
            System.out.println("preview API structured concurrency не используется; часы — System.nanoTime (монотонные)");
            System.out.println("structured concurrency связывает подзадачи с областью вызова и отменяет их при выходе");
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        }
    }

    static long remaining(long deadline) throws TimeoutException {
        long left = deadline - System.nanoTime();
        if (left <= 0) {
            throw new TimeoutException("общий deadline истёк");
        }
        return left;
    }

    static ThreadFactory named(String prefix, AtomicInteger number) {
        return runnable -> new Thread(runnable, prefix + "-" + number.incrementAndGet());
    }

    record Enrollment(String courseCode) {
    }
}
