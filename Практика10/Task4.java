package JavaW.Practice10;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Task4 {
    static final int BAD_POOL = 2;
    static final int BLOCKING_TASKS = 64;
    static final int CPU_LIMIT = 4;
    static final int LOOP = 200_000;

    public static void main(String[] args) throws Exception {
        int cpuThreads = Math.max(2, Math.min(Runtime.getRuntime().availableProcessors(), CPU_LIMIT));
        ExecutorService bad = Executors.newFixedThreadPool(BAD_POOL, named("bad", new AtomicInteger()));
        ExecutorService cpu = Executors.newFixedThreadPool(cpuThreads, named("cpu", new AtomicInteger()));
        ExecutorService virtualIo = Executors.newVirtualThreadPerTaskExecutor();
        try {
            CountDownLatch gate = new CountDownLatch(1);
            CountDownLatch blockingStarted = new CountDownLatch(BAD_POOL);
            List<Future<Integer>> blocking = new ArrayList<>();
            for (int i = 0; i < BAD_POOL; i++) {
                blocking.add(bad.submit(() -> {
                    blockingStarted.countDown();
                    gate.await();
                    return 1;
                }));
            }
            if (!blockingStarted.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("blocking-задачи не стартовали");
            }

            AtomicBoolean cpuStarted = new AtomicBoolean();
            Future<Long> cpuInBadPool = bad.submit(() -> {
                cpuStarted.set(true);
                return compute();
            });
            boolean starved;
            try {
                cpuInBadPool.get(100, TimeUnit.MILLISECONDS);
                starved = false;
            } catch (TimeoutException e) {
                starved = true;
            }
            System.out.println("starvation: CPU-задача не стартовала за 100 ms=" + starved
                    + ", потоков в bad executor=" + BAD_POOL + ", cpuStarted=" + cpuStarted.get());
            gate.countDown();
            awaitAll(blocking, 5);
            System.out.println("compute в bad executor=" + cpuInBadPool.get(5, TimeUnit.SECONDS));

            ComputeResult result = cpu.submit(Task4::computeTask).get(10, TimeUnit.SECONDS);
            System.out.println("cpu executor: потоков=" + cpuThreads + " (по числу ядер, ограничено " + CPU_LIMIT
                    + "), поток=" + result.thread() + ", virtual=" + result.virtual() + ", sum=" + result.sum());

            CountDownLatch virtualReady = new CountDownLatch(BLOCKING_TASKS);
            CountDownLatch virtualGate = new CountDownLatch(1);
            List<Future<Boolean>> ioFutures = new ArrayList<>();
            for (int i = 0; i < BLOCKING_TASKS; i++) {
                ioFutures.add(virtualIo.submit(() -> {
                    virtualReady.countDown();
                    virtualGate.await();
                    return Thread.currentThread().isVirtual();
                }));
            }
            if (!virtualReady.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("virtual-задачи не стартовали");
            }
            virtualGate.countDown();
            boolean allVirtual = true;
            for (Future<Boolean> future : ioFutures) {
                allVirtual &= future.get(5, TimeUnit.SECONDS);
            }
            System.out.println("virtual blocking executor: задач=" + BLOCKING_TASKS
                    + ", все virtual=" + allVirtual + ", новых platform threads в пуле I/O нет");
            System.out.println("virtual threads масштабируют ожидание, но не ускоряют CPU-bound код");
        } finally {
            shutdown(bad);
            shutdown(cpu);
            shutdown(virtualIo);
        }
    }

    static ComputeResult computeTask() {
        return new ComputeResult(compute(), Thread.currentThread().isVirtual(), Thread.currentThread().getName());
    }

    static long compute() {
        long sum = 0;
        for (int i = 0; i < LOOP; i++) {
            sum += (long) i * i % 97;
        }
        return sum;
    }

    static void awaitAll(List<? extends Future<?>> futures, long seconds) throws Exception {
        for (Future<?> future : futures) {
            future.get(seconds, TimeUnit.SECONDS);
        }
    }

    static ThreadFactory named(String prefix, AtomicInteger number) {
        return runnable -> new Thread(runnable, prefix + "-" + number.incrementAndGet());
    }

    static void shutdown(ExecutorService executor) throws InterruptedException {
        executor.shutdown();
        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    }

    record ComputeResult(long sum, boolean virtual, String thread) {
    }
}
