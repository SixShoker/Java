package JavaW.Practice10;

import java.io.IOException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Task1 {
    static final long GET_TIMEOUT_MS = 80;

    public static void main(String[] args) throws Exception {
        AtomicInteger number = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(3, runnable ->
                new Thread(runnable, "future-" + number.incrementAndGet()));
        try {
            Future<?> runnableResult = pool.submit(() ->
                    System.out.println("Runnable: поток=" + Thread.currentThread().getName() + ", результата нет"));
            Object runnableValue = runnableResult.get(2, TimeUnit.SECONDS);
            System.out.println("Runnable: Future.get -> " + runnableValue + ", checked exception объявить нельзя");

            Future<String> callableResult = pool.submit(() -> "CALLABLE_RESULT");
            String value = callableResult.get(2, TimeUnit.SECONDS);
            System.out.println("Callable: Future.get -> " + value);

            Future<String> failed = pool.submit(() -> {
                throw new IOException("проверенный сбой чтения курса");
            });
            try {
                failed.get(2, TimeUnit.SECONDS);
            } catch (ExecutionException e) {
                System.out.println("ошибка вычисления: " + e.getCause().getClass().getSimpleName()
                        + ": " + e.getCause().getMessage());
            }

            CountDownLatch never = new CountDownLatch(1);
            CountDownLatch finished = new CountDownLatch(1);
            AtomicBoolean closed = new AtomicBoolean();
            AtomicReference<String> outcome = new AtomicReference<>();
            Future<String> slow = pool.submit(() -> {
                Resource resource = new Resource(closed);
                try {
                    never.await();
                    return "результат не получен";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "прервано, флаг восстановлен";
                } finally {
                    resource.close();
                    outcome.set("флаг восстановлен=" + Thread.currentThread().isInterrupted()
                            + ", ресурс закрыт=" + closed.get());
                    finished.countDown();
                }
            });

            try {
                slow.get(GET_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                throw new AssertionError("ожидался timeout");
            } catch (TimeoutException e) {
                System.out.println("timeout вычисления: Future.get не вернул результат за " + GET_TIMEOUT_MS + " ms");
            }
            System.out.println("повторного get без нового бюджета нет");
            boolean cancelled = slow.cancel(true);
            if (!finished.await(2, TimeUnit.SECONDS)) {
                throw new AssertionError("задача не ответила на interrupt");
            }
            System.out.println("cancel(true)=" + cancelled + ", isCancelled=" + slow.isCancelled());
            System.out.println("реакция задачи: " + outcome.get());
            try {
                slow.get(50, TimeUnit.MILLISECONDS);
            } catch (CancellationException e) {
                System.out.println("после cancel: CancellationException вместо результата");
            }
            System.out.println("interrupt — запрос: задача сама решает, где остановиться и что освободить");
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        }
    }

    static final class Resource implements AutoCloseable {
        private final AtomicBoolean closed;

        Resource(AtomicBoolean closed) {
            this.closed = closed;
        }

        @Override
        public void close() {
            closed.set(true);
        }
    }
}
