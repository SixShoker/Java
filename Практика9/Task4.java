package JavaW.Practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task4 {
    static final int CAPACITY = 5;
    static final int PRODUCERS = 3;
    static final int CONSUMERS = 2;
    static final int PER_PRODUCER = 100;
    static final Request POISON = new Request(-1);

    public static void main(String[] args) throws Exception {
        pipelineWithThreads();
        pipelineWithExecutor();
    }

    static void pipelineWithThreads() throws Exception {
        BlockingQueue<Request> queue = new ArrayBlockingQueue<>(CAPACITY);
        AtomicInteger produced = new AtomicInteger();
        AtomicInteger consumed = new AtomicInteger();
        AtomicInteger maxQueue = new AtomicInteger();
        CountDownLatch producersDone = new CountDownLatch(PRODUCERS);
        List<Thread> threads = new ArrayList<>();

        for (int p = 0; p < PRODUCERS; p++) {
            int producer = p;
            Thread thread = new Thread(() -> {
                try {
                    for (int i = 0; i < PER_PRODUCER; i++) {
                        queue.put(new Request(producer * PER_PRODUCER + i));
                        produced.incrementAndGet();
                        maxQueue.accumulateAndGet(queue.size(), Math::max);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    producersDone.countDown();
                }
            }, "producer-" + p);
            threads.add(thread);
        }

        List<Thread> consumers = new ArrayList<>();
        for (int c = 0; c < CONSUMERS; c++) {
            Thread thread = new Thread(() -> {
                try {
                    while (true) {
                        Request request = queue.take();
                        if (request == POISON) {
                            return;
                        }
                        consumed.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "consumer-" + c);
            consumers.add(thread);
            threads.add(thread);
        }

        threads.forEach(Thread::start);
        if (!producersDone.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("producers не завершились");
        }
        for (int c = 0; c < CONSUMERS; c++) {
            queue.put(POISON);
        }
        for (Thread consumer : consumers) {
            consumer.join(5000);
            if (consumer.isAlive()) {
                consumer.interrupt();
            }
        }
        System.out.println("plain threads: произведено=" + produced.get()
                + ", обработано=" + consumed.get() + ", maxQueue=" + maxQueue.get()
                + ", capacity=" + CAPACITY);
        System.out.println("put блокируется при полной очереди, take — при пустой; busy waiting отсутствует");
        System.out.println("ёмкость очереди создаёт backpressure: producers ждут, пока consumers освободят место");
    }

    static void pipelineWithExecutor() throws Exception {
        int cpu = Runtime.getRuntime().availableProcessors();
        int blockingPool = Math.max(4, cpu * 2);
        System.out.println("размер пула: CPU-bound=" + cpu + ", blocking=" + blockingPool);

        BlockingQueue<Request> queue = new ArrayBlockingQueue<>(CAPACITY);
        AtomicInteger consumed = new AtomicInteger();
        Set<String> consumerNames = ConcurrentHashMap.newKeySet();

        ExecutorService producerPool = Executors.newFixedThreadPool(PRODUCERS, named("producer-"));
        ExecutorService consumerPool = Executors.newFixedThreadPool(CONSUMERS, named("consumer-"));
        List<Future<?>> producers = new ArrayList<>();
        List<Future<?>> consumers = new ArrayList<>();

        for (int p = 0; p < PRODUCERS; p++) {
            int producer = p;
            producers.add(producerPool.submit(() -> {
                try {
                    for (int i = 0; i < PER_PRODUCER; i++) {
                        queue.put(new Request(producer * PER_PRODUCER + i));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        for (int c = 0; c < CONSUMERS; c++) {
            consumers.add(consumerPool.submit(() -> {
                try {
                    while (true) {
                        Request request = queue.take();
                        if (request == POISON) {
                            return;
                        }
                        consumed.incrementAndGet();
                        consumerNames.add(Thread.currentThread().getName());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }

        try {
            for (Future<?> producer : producers) {
                producer.get(20, TimeUnit.SECONDS);
            }
            for (int c = 0; c < CONSUMERS; c++) {
                queue.put(POISON);
            }
            consumerPool.shutdown();
            if (!consumerPool.awaitTermination(5, TimeUnit.SECONDS)) {
                consumerPool.shutdownNow();
            }
            for (Future<?> consumer : consumers) {
                consumer.get(1, TimeUnit.SECONDS);
            }
        } finally {
            producerPool.shutdown();
            if (!producerPool.awaitTermination(5, TimeUnit.SECONDS)) {
                producerPool.shutdownNow();
            }
            consumerPool.shutdownNow();
        }

        System.out.println("executor pipeline: обработано=" + consumed.get()
                + " из " + (PRODUCERS * PER_PRODUCER));
        System.out.println("имена consumer-потоков: " + new java.util.TreeSet<>(consumerNames));
        System.out.println("shutdown + awaitTermination(5s) + аварийный shutdownNow в finally");
    }

    static ThreadFactory named(String prefix) {
        AtomicInteger sequence = new AtomicInteger();
        return runnable -> new Thread(runnable, prefix + sequence.incrementAndGet());
    }

    record Request(int id) {
    }
}
