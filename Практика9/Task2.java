package JavaW.Practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Task2 {
    static final long START_PROTOCOL = 1_000_000L;
    static final int TRIALS = 5;
    static final int THREADS = 16;
    static final int PER_THREAD = 100_000;

    public static void main(String[] args) throws Exception {
        System.out.println("--- обычный boolean stop ---");
        int plainFailures = 0;
        for (int trial = 1; trial <= TRIALS; trial++) {
            PlainFlagWorker worker = new PlainFlagWorker();
            boolean observed = runFlagTrial(worker);
            if (!observed) {
                plainFailures++;
            }
            System.out.println("trial " + trial + ": флаг замечен=" + observed
                    + ", итераций=" + worker.iterations);
        }
        System.out.println("некорректный вариант не увидел stop в " + plainFailures
                + " из " + TRIALS + " запусков: гарантии видимости нет");

        System.out.println("--- volatile boolean stop ---");
        int volatileFailures = 0;
        for (int trial = 1; trial <= TRIALS; trial++) {
            VolatileFlagWorker worker = new VolatileFlagWorker();
            boolean observed = runFlagTrial(worker);
            if (!observed) {
                volatileFailures++;
            }
            System.out.println("trial " + trial + ": флаг замечен=" + observed
                    + ", итераций=" + worker.iterations);
        }
        System.out.println("volatile-вариант не увидел stop в " + volatileFailures
                + " из " + TRIALS + " запусков");

        System.out.println("--- volatile не делает counter++ атомарным ---");
        VolatileCounter counter = new VolatileCounter();
        int actual = runIncrements(counter, THREADS, PER_THREAD);
        int expected = THREADS * PER_THREAD;
        System.out.println("ожидалось: " + expected + ", получено: " + actual
                + ", потеряно: " + (expected - actual));
        System.out.println("volatile гарантирует видимость записи, но не атомарность read-modify-write");
        System.out.println("для составной операции нужна синхронизация или AtomicInteger");
        System.out.println("daemon-потоки некорректного варианта будут сняты при завершении JVM");
    }

    static boolean runFlagTrial(FlagWorker worker) throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch reached = new CountDownLatch(1);
        Thread thread = new Thread(worker.task(started, reached), "flag-worker");
        thread.setDaemon(true);
        thread.start();
        if (!started.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("worker не стартовал");
        }
        if (!reached.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("worker не дошёл до протокольной точки");
        }
        worker.requestStop();
        thread.join(1000);
        return !thread.isAlive();
    }

    static int runIncrements(VolatileCounter counter, int threads, int perThread) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    for (int j = 0; j < perThread; j++) {
                        counter.inc();
                    }
                }));
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get(20, TimeUnit.SECONDS);
            }
            return counter.value;
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    interface FlagWorker {
        Runnable task(CountDownLatch started, CountDownLatch reached);

        void requestStop();
    }

    static final class PlainFlagWorker implements FlagWorker {
        boolean stop;
        volatile long iterations;

        @Override
        public Runnable task(CountDownLatch started, CountDownLatch reached) {
            return () -> {
                started.countDown();
                long i = 0;
                while (!stop) {
                    i++;
                    if (i == START_PROTOCOL) {
                        reached.countDown();
                    }
                }
                iterations = i;
            };
        }

        @Override
        public void requestStop() {
            stop = true;
        }
    }

    static final class VolatileFlagWorker implements FlagWorker {
        volatile boolean stop;
        volatile long iterations;

        @Override
        public Runnable task(CountDownLatch started, CountDownLatch reached) {
            return () -> {
                started.countDown();
                long i = 0;
                while (!stop) {
                    i++;
                    if (i == START_PROTOCOL) {
                        reached.countDown();
                    }
                }
                iterations = i;
            };
        }

        @Override
        public void requestStop() {
            stop = true;
        }
    }

    static final class VolatileCounter {
        volatile int value;

        void inc() {
            value++;
        }
    }
}
