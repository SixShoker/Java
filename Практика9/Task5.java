package JavaW.Practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class Task5 {
    static final int THREADS = 8;

    public static void main(String[] args) throws Exception {
        long safe = run(new AtomicCounter(), THREADS);
        TestKit.check("safe counter: " + safe, safe == THREADS);

        long broken = run(new BrokenCounter(THREADS), THREADS);
        TestKit.check("гонка воспроизведена: value=" + broken + " < " + THREADS, broken < THREADS);

        long repeated = run(new BrokenCounter(THREADS), THREADS);
        TestKit.check("детерминированный повтор: value=" + repeated, repeated == broken);

        System.out.println("CountDownLatch управляет моментом старта");
        System.out.println("CyclicBarrier задаёт точку протокола между read и write");
        System.out.println("Future.get(5s) задаёт timeout, executor освобождается в finally");
        System.out.println("Thread.sleep как средство синхронизации не используется");
    }

    static long run(Counter counter, int threads) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    counter.inc();
                }));
            }
            if (!ready.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("потоки не готовы");
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get(5, TimeUnit.SECONDS);
            }
            return counter.value();
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    interface Counter {
        void inc();

        long value();
    }

    static final class AtomicCounter implements Counter {
        private final AtomicLong value = new AtomicLong();

        @Override
        public void inc() {
            value.incrementAndGet();
        }

        @Override
        public long value() {
            return value.get();
        }
    }

    static final class BrokenCounter implements Counter {
        private final CyclicBarrier barrier;
        private long value;

        BrokenCounter(int parties) {
            barrier = new CyclicBarrier(parties);
        }

        @Override
        public void inc() {
            long read = value;
            try {
                barrier.await(2, TimeUnit.SECONDS);
            } catch (Exception e) {
                throw new IllegalStateException("протокол нарушен", e);
            }
            value = read + 1;
        }

        @Override
        public long value() {
            return value;
        }
    }

    static final class TestKit {
        static void check(String name, boolean condition) {
            if (!condition) {
                throw new AssertionError(name);
            }
            System.out.println("PASS " + name);
        }
    }
}
