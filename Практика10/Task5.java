package JavaW.Practice10;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task5 {
    static final int TASKS = 200;
    static final int PLATFORM_POOL = 32;

    public static void main(String[] args) throws Exception {
        AtomicInteger platformThreads = new AtomicInteger();
        AtomicInteger virtualPlatformThreads = new AtomicInteger();
        Observation platform = run("platform",
                Executors.newFixedThreadPool(PLATFORM_POOL, named("platform", platformThreads)),
                PLATFORM_POOL, platformThreads);
        Observation virtual = run("virtual", Executors.newVirtualThreadPerTaskExecutor(), TASKS,
                virtualPlatformThreads);
        print(platform);
        print(virtual);
        System.out.println("блокирующая операция — CountDownLatch.await, не sleep как модель CPU-работы");
        System.out.println("это учебное наблюдение, не JMH benchmark; heap delta оценочная из-за GC");
    }

    static Observation run(String name, ExecutorService executor, int readyCount,
                           AtomicInteger platformThreads) throws Exception {
        long heapBefore = usedHeapKb();
        CountDownLatch ready = new CountDownLatch(readyCount);
        CountDownLatch gate = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        boolean released = false;
        try {
            long started = System.nanoTime();
            for (int i = 0; i < TASKS; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    gate.await();
                    return Thread.currentThread().isVirtual();
                }));
            }
            if (!ready.await(10, TimeUnit.SECONDS)) {
                throw new AssertionError(name + ": задачи не готовы");
            }
            gate.countDown();
            released = true;
            boolean allVirtual = true;
            for (Future<Boolean> future : futures) {
                allVirtual &= future.get(10, TimeUnit.SECONDS);
            }
            long elapsedNanos = System.nanoTime() - started;
            return new Observation(name, elapsedNanos / 1_000_000.0, TASKS, platformThreads.get(),
                    Math.max(0, usedHeapKb() - heapBefore), allVirtual);
        } finally {
            if (!released) {
                gate.countDown();
            }
            executor.shutdown();
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }
    }

    static long usedHeapKb() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / 1024;
    }

    static void print(Observation observation) {
        System.out.printf(Locale.ROOT,
                "%s: задачи=%d, время=%.2f ms, создано platform threads=%d, heap delta=%d KB, virtual=%s%n",
                observation.name(), observation.tasks(), observation.elapsedMs(), observation.platformThreads(),
                observation.heapDeltaKb(), observation.allVirtual());
    }

    static ThreadFactory named(String prefix, AtomicInteger number) {
        return runnable -> new Thread(runnable, prefix + "-" + number.incrementAndGet());
    }

    record Observation(String name, double elapsedMs, int tasks, int platformThreads,
                       long heapDeltaKb, boolean allVirtual) {
    }
}
