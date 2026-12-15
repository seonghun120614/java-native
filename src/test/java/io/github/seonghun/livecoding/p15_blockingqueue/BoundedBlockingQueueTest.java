package io.github.seonghun.livecoding.p15_blockingqueue;

import io.github.seonghun.livecoding.support.Perf;
import io.github.seonghun.livecoding.support.Reflect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[15] 유한 블로킹 큐 (동시성)")
class BoundedBlockingQueueTest {

    private static <T> BoundedBlockingQueue<T> newQueue(int capacity) {
        return new BoundedBlockingQueueSolution<>(capacity);
    }

    private interface Interruptible {
        void run() throws Exception;
    }

    private static Thread start(String name, AtomicReference<Throwable> error, Interruptible body) {
        Thread t = new Thread(() -> {
            try {
                body.run();
            } catch (Throwable e) {
                error.compareAndSet(null, e);
            }
        }, name);
        t.setDaemon(true); // 데드락이 나도 JVM 이 종료되도록
        t.start();
        return t;
    }

    /** 스레드가 WAITING 상태(=busy-wait 아님)로 블록될 때까지 기다린다. */
    private static void awaitBlocked(Thread t) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2000;
        Thread.State s;
        while ((s = t.getState()) != Thread.State.WAITING && System.currentTimeMillis() < deadline) {
            if (!t.isAlive()) fail(t.getName() + " 가 블록되지 않고 바로 반환됨");
            Thread.sleep(5);
        }
        assertEquals(Thread.State.WAITING, s,
                t.getName() + " 상태가 " + s + " — 블록 대기는 wait()/Condition.await() 로 (RUNNABLE=스핀, TIMED_WAITING=sleep 루프)");
    }

    @Nested
    @DisplayName("기본 (단일 스레드)")
    class Basic {
        @Test
        void fifo() throws InterruptedException {
            BoundedBlockingQueue<Integer> q = newQueue(3);
            assertEquals(3, q.capacity());
            q.put(1);
            q.put(2);
            q.put(3);
            assertEquals(3, q.size());
            assertEquals(1, q.take());
            q.put(4);
            assertEquals(2, q.take());
            assertEquals(3, q.take());
            assertEquals(4, q.take());
            assertEquals(0, q.size());
        }

        @Test
        @DisplayName("원형 버퍼 인덱스가 여러 바퀴 돌아도 정상")
        void wrapAround() throws InterruptedException {
            BoundedBlockingQueue<Integer> q = newQueue(3);
            for (int i = 0; i < 100; i++) {
                q.put(i);
                q.put(i + 1000);
                assertEquals(i, q.take());
                assertEquals(i + 1000, q.take());
            }
            assertEquals(0, q.size());
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("capacity <= 0 은 IllegalArgumentException")
        void invalidCapacity() {
            assertThrows(IllegalArgumentException.class, () -> newQueue(0));
            assertThrows(IllegalArgumentException.class, () -> newQueue(-5));
        }

        @Test
        @DisplayName("null 원소는 NullPointerException")
        void nullItem() {
            BoundedBlockingQueue<String> q = newQueue(1);
            assertThrows(NullPointerException.class, () -> q.put(null));
            assertEquals(0, q.size());
        }

        @Test
        @DisplayName("빈 큐에서 take 는 블록 → put 하면 깨어남")
        void takeBlocksUntilPut() throws Exception {
            BoundedBlockingQueue<String> q = newQueue(1);
            AtomicReference<Throwable> err = new AtomicReference<>();
            AtomicReference<String> got = new AtomicReference<>();
            Thread taker = start("taker", err, () -> got.set(q.take()));
            awaitBlocked(taker);
            assertNull(got.get());
            q.put("hello");
            taker.join(2000);
            assertFalse(taker.isAlive(), "put 이후에도 taker 가 깨어나지 않음");
            assertNull(err.get());
            assertEquals("hello", got.get());
        }

        @Test
        @DisplayName("가득 찬 큐에서 put 은 블록 → take 하면 깨어남")
        void putBlocksUntilTake() throws Exception {
            BoundedBlockingQueue<Integer> q = newQueue(1);
            q.put(1);
            AtomicReference<Throwable> err = new AtomicReference<>();
            Thread putter = start("putter", err, () -> q.put(2));
            awaitBlocked(putter);
            assertEquals(1, q.size());
            assertEquals(1, q.take());
            putter.join(2000);
            assertFalse(putter.isAlive(), "take 이후에도 putter 가 깨어나지 않음");
            assertNull(err.get());
            assertEquals(2, q.take());
        }

        @Test
        @DisplayName("블록 중 인터럽트 → InterruptedException")
        void interrupt() throws Exception {
            BoundedBlockingQueue<Integer> q = newQueue(1);
            AtomicReference<Throwable> err = new AtomicReference<>();
            AtomicBoolean interrupted = new AtomicBoolean();
            Thread taker = start("taker", err, () -> {
                try {
                    q.take();
                } catch (InterruptedException e) {
                    interrupted.set(true);
                }
            });
            awaitBlocked(taker);
            taker.interrupt();
            taker.join(2000);
            assertFalse(taker.isAlive());
            assertNull(err.get());
            assertTrue(interrupted.get(), "InterruptedException 이 전파되지 않음");
        }

        @Test
        @DisplayName("java.util.concurrent 큐/컬렉션 사용 금지")
        void noJucCollections() throws InterruptedException {
            BoundedBlockingQueue<Integer> q = newQueue(2);
            q.put(1);
            Reflect.assertNoFieldValue(q,
                    v -> v.getClass().getPackageName().equals("java.util.concurrent"),
                    "java.util.concurrent 컬렉션 사용 금지 (locks/atomic 은 허용)");
        }
    }

    @Nested
    @DisplayName("동시성 스트레스")
    class Stress {
        @ParameterizedTest(name = "capacity = {0}")
        @ValueSource(ints = {1, 2, 16})
        @DisplayName("생산자 4 × 소비자 4, 원소 200,000개 — 유실/중복/데드락 없음")
        void manyProducersConsumers(int capacity) {
            int producers = 4, consumers = 4, perProducer = 50_000;
            int total = producers * perProducer;
            BoundedBlockingQueue<Integer> q = newQueue(capacity);
            AtomicReference<Throwable> err = new AtomicReference<>();
            AtomicReferenceArray<Boolean> seen = new AtomicReferenceArray<>(total);
            AtomicLong sum = new AtomicLong();
            int poison = -1;

            Perf.within(15_000, "데드락 없음 (if 대신 while? notify 대신 notifyAll / 조건 분리?)", () -> {
                List<Thread> ps = new ArrayList<>();
                List<Thread> cs = new ArrayList<>();
                for (int c = 0; c < consumers; c++) {
                    cs.add(start("consumer-" + c, err, () -> {
                        while (true) {
                            int v = q.take();
                            if (v == poison) return;
                            if (seen.getAndSet(v, Boolean.TRUE) != null) throw new AssertionError("중복 원소: " + v);
                            sum.addAndGet(v);
                        }
                    }));
                }
                for (int p = 0; p < producers; p++) {
                    int base = p * perProducer;
                    ps.add(start("producer-" + p, err, () -> {
                        for (int i = 0; i < perProducer; i++) q.put(base + i);
                    }));
                }
                for (Thread t : ps) t.join();
                for (int c = 0; c < consumers; c++) q.put(poison);
                for (Thread t : cs) t.join();
                return null;
            });

            assertNull(err.get(), () -> "스레드 내부 오류: " + err.get());
            assertEquals((long) total * (total - 1) / 2, sum.get(), "원소 유실 또는 오염");
            for (int i = 0; i < total; i++) assertNotNull(seen.get(i), "유실된 원소: " + i);
            assertEquals(0, q.size());
        }
    }
}
