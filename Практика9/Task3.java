package JavaW.Practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

public class Task3 {
    public static void main(String[] args) throws Exception {
        SessionRegistry registry = new SessionRegistry();
        AtomicInteger created = new AtomicInteger();
        runConcurrent(32, index -> {
            if (registry.create("session-1", "owner-" + index)) {
                created.incrementAndGet();
            }
        });
        System.out.println("созданий одной сессии: " + created.get() + ", размер реестра: " + registry.size());
        System.out.println("владелец: " + registry.owner("session-1").orElse("нет"));
        System.out.println("putIfAbsent атомарен: create успешен ровно у одного потока");

        SessionRegistry many = new SessionRegistry();
        AtomicInteger successes = new AtomicInteger();
        runConcurrent(16, index -> {
            for (int id = index; id < 1000; id += 16) {
                if (many.create("S-" + id, "owner-" + index)) {
                    successes.incrementAndGet();
                }
            }
        });
        System.out.println("уникальных сессий создано: " + successes.get() + " из 1000, размер: " + many.size());

        String first = registry.getOrCreate("session-1", "replacement");
        String second = registry.getOrCreate("session-2", "owner-new");
        System.out.println("computeIfAbsent не заменяет существующую: " + first);
        System.out.println("computeIfAbsent создаёт отсутствующую: " + second);
        System.out.println("итоговый размер: " + registry.size());
        System.out.println("операция «создать, только если отсутствует» атомарна на уровне ключа");
    }

    static void runConcurrent(int threads, IntConsumer task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                int index = i;
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    task.accept(index);
                }));
            }
            if (!ready.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("потоки не готовы");
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get(20, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    static final class SessionRegistry {
        private final ConcurrentHashMap<String, String> sessions = new ConcurrentHashMap<>();

        boolean create(String id, String owner) {
            return sessions.putIfAbsent(id, owner) == null;
        }

        String getOrCreate(String id, String owner) {
            return sessions.computeIfAbsent(id, key -> owner);
        }

        Optional<String> owner(String id) {
            return Optional.ofNullable(sessions.get(id));
        }

        int size() {
            return sessions.size();
        }
    }
}
