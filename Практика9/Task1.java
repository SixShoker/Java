package JavaW.Practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Task1 {
    static final int THREADS = 16;
    static final int PER_THREAD = 200_000;
    static final int TRIALS = 20;

    public static void main(String[] args) throws Exception {
        long expected = (long) THREADS * PER_THREAD;
        int mismatches = 0;
        long sample = -1;
        for (int trial = 0; trial < TRIALS; trial++) {
            long actual = run(new BrokenCounter());
            if (actual != expected) {
                mismatches++;
                sample = actual;
            }
        }
        System.out.println("ожидаемое значение: " + expected);
        System.out.println("BrokenCounter (read -> compute -> write): несовпадений "
                + mismatches + " из " + TRIALS + ", пример=" + sample);
        System.out.println("counter++ разложен на чтение value, вычисление value+1 и запись результата");

        long method = run(new SynchronizedMethodCounter());
        long block = run(new SynchronizedBlockCounter());
        System.out.println("synchronized method: " + method + ", инвариант сохранён=" + (method == expected));
        System.out.println("synchronized block:  " + block + ", инвариант сохранён=" + (block == expected));
        System.out.println("инвариант: value == THREADS * PER_THREAD, объект-монитор: this");
        System.out.println("метод блокирует весь вызов, минимальный блок — только составную операцию");
    }

    static long run(Counter counter) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < THREADS; i++) {
                futures.add(pool.submit(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    for (int j = 0; j < PER_THREAD; j++) {
                        counter.inc();
                    }
                }));
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get(20, TimeUnit.SECONDS);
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

    static final class BrokenCounter implements Counter {
        private long value;

        @Override
        public void inc() {
            long read = value;
            long computed = read + 1;
            value = computed;
        }

        @Override
        public long value() {
            return value;
        }
    }

    static final class SynchronizedMethodCounter implements Counter {
        private long value;

        @Override
        public synchronized void inc() {
            value++;
        }

        @Override
        public synchronized long value() {
            return value;
        }
    }

    static final class SynchronizedBlockCounter implements Counter {
        private long value;

        @Override
        public void inc() {
            synchronized (this) {
                value++;
            }
        }

        @Override
        public synchronized long value() {
            return value;
        }
    }
}
