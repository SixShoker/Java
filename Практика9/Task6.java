package JavaW.Practice9;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class Task6 {
    static final int CAPACITY = 50;
    static final int THREADS = 32;
    static final int STUDENTS = 200;
    static final int ATTEMPTS_PER_THREAD = 60;
    static final int ROUNDS = 5;

    public static void main(String[] args) throws Exception {
        runVariant("synchronized (coarse-grained)", () -> new SynchronizedSession(CAPACITY));
        runVariant("ReentrantLock (минимальный участок)", () -> new LockSession(CAPACITY));
        runVariant("AtomicInteger + ConcurrentHashMap", () -> new AtomicSession(CAPACITY));
        System.out.println("во всех вариантах: успешных записей <= capacity, дубликатов нет, отказ не меняет состояние");
    }

    static void runVariant(String name, Supplier<Session> factory) throws Exception {
        long elapsedNanos = 0;
        int lastSuccess = 0;
        for (int round = 1; round <= ROUNDS; round++) {
            Session session = factory.get();
            AtomicInteger successes = new AtomicInteger();
            Set<Long> successfulIds = ConcurrentHashMap.newKeySet();
            AtomicInteger duplicates = new AtomicInteger();

            long started = System.nanoTime();
            runConcurrent(THREADS, index -> {
                for (int k = 0; k < ATTEMPTS_PER_THREAD; k++) {
                    long studentId = ((index + (long) k * THREADS) % STUDENTS) + 1;
                    if (session.enroll(studentId)) {
                        successes.incrementAndGet();
                        if (!successfulIds.add(studentId)) {
                            duplicates.incrementAndGet();
                        }
                    }
                }
            });
            elapsedNanos += System.nanoTime() - started;

            int enrolled = session.enrolled();
            if (enrolled > CAPACITY) {
                throw new AssertionError(name + ": enrolled > capacity");
            }
            if (enrolled != successes.get()) {
                throw new AssertionError(name + ": enrolled=" + enrolled + ", successes=" + successes.get());
            }
            if (duplicates.get() != 0) {
                throw new AssertionError(name + ": студент занял место дважды");
            }
            for (long studentId : successfulIds) {
                if (!session.isEnrolled(studentId)) {
                    throw new AssertionError(name + ": успешный студент отсутствует в реестре");
                }
            }
            if (enrolled != CAPACITY) {
                throw new AssertionError(name + ": capacity не заполнена, enrolled=" + enrolled);
            }

            int before = session.enrolled();
            boolean rejectedNew = session.enroll(10_000L + round);
            if (rejectedNew || session.enrolled() != before) {
                throw new AssertionError(name + ": отказ изменил состояние");
            }
            long existing = successfulIds.iterator().next();
            boolean rejectedDuplicate = session.enroll(existing);
            if (rejectedDuplicate || session.enrolled() != before) {
                throw new AssertionError(name + ": повторная запись изменила состояние");
            }
            lastSuccess = successes.get();
        }
        System.out.println(name + ": успешных=" + lastSuccess + ", capacity=" + CAPACITY
                + ", среднее время=" + (elapsedNanos / ROUNDS / 1_000_000.0) + " ms, инварианты OK");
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

    interface Session {
        boolean enroll(long studentId);

        int enrolled();

        boolean isEnrolled(long studentId);
    }

    static final class SynchronizedSession implements Session {
        private final int capacity;
        private final Set<Long> students = new HashSet<>();

        SynchronizedSession(int capacity) {
            this.capacity = capacity;
        }

        @Override
        public synchronized boolean enroll(long studentId) {
            if (students.contains(studentId) || students.size() >= capacity) {
                return false;
            }
            students.add(studentId);
            return true;
        }

        @Override
        public synchronized int enrolled() {
            return students.size();
        }

        @Override
        public synchronized boolean isEnrolled(long studentId) {
            return students.contains(studentId);
        }
    }

    static final class LockSession implements Session {
        private final int capacity;
        private final Set<Long> students = new HashSet<>();
        private final ReentrantLock lock = new ReentrantLock();

        LockSession(int capacity) {
            this.capacity = capacity;
        }

        @Override
        public boolean enroll(long studentId) {
            lock.lock();
            try {
                if (students.contains(studentId) || students.size() >= capacity) {
                    return false;
                }
                students.add(studentId);
                return true;
            } finally {
                lock.unlock();
            }
        }

        @Override
        public int enrolled() {
            lock.lock();
            try {
                return students.size();
            } finally {
                lock.unlock();
            }
        }

        @Override
        public boolean isEnrolled(long studentId) {
            lock.lock();
            try {
                return students.contains(studentId);
            } finally {
                lock.unlock();
            }
        }
    }

    static final class AtomicSession implements Session {
        private final int capacity;
        private final AtomicInteger seats = new AtomicInteger();
        private final Set<Long> students = ConcurrentHashMap.newKeySet();

        AtomicSession(int capacity) {
            this.capacity = capacity;
        }

        @Override
        public boolean enroll(long studentId) {
            if (!students.add(studentId)) {
                return false;
            }
            while (true) {
                int current = seats.get();
                if (current >= capacity) {
                    students.remove(studentId);
                    return false;
                }
                if (seats.compareAndSet(current, current + 1)) {
                    return true;
                }
            }
        }

        @Override
        public int enrolled() {
            return seats.get();
        }

        @Override
        public boolean isEnrolled(long studentId) {
            return students.contains(studentId);
        }
    }
}
