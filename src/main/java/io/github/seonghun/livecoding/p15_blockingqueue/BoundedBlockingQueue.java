package io.github.seonghun.livecoding.p15_blockingqueue;

/**
 * [문제 15] 유한 블로킹 큐 (동시성)                    난이도 ★★★★★ · 권장 30분
 *
 * <p>여러 스레드가 동시에 사용하는 용량 제한 FIFO 큐를 구현하라.
 * 구현 클래스는 {@code public BoundedBlockingQueueSolution(int capacity)} 생성자를 가진다.
 *
 * <h3>동작</h3>
 * <ul>
 *   <li>{@link #put}: 큐가 가득 차 있으면 빈 자리가 생길 때까지 <b>블록</b>.</li>
 *   <li>{@link #take}: 큐가 비어 있으면 원소가 생길 때까지 <b>블록</b>. 가장 먼저 들어온 원소를 꺼낸다.</li>
 *   <li>블록 중 인터럽트되면 {@link InterruptedException} 을 던진다.</li>
 *   <li>{@code capacity <= 0} → {@link IllegalArgumentException}, null 원소 → {@link NullPointerException}.</li>
 * </ul>
 *
 * <h3>제약</h3>
 * <ul>
 *   <li>{@code java.util.concurrent} 의 큐/컬렉션 사용 금지 (BlockingQueue, ConcurrentLinkedQueue 등).
 *       {@code java.util.concurrent.locks} 와 {@code synchronized / wait / notify} 는 사용 가능.</li>
 *   <li>바쁜 대기(busy-wait, sleep 루프) 금지.</li>
 *   <li>생산자/소비자가 각각 여러 개여도 데드락·원소 유실·중복이 없어야 한다.</li>
 * </ul>
 *
 * <h3>생각해볼 것</h3>
 * {@code if} vs {@code while} 로 조건 대기, {@code notify} vs {@code notifyAll}, 조건 변수 분리 (notFull / notEmpty)
 */
public interface BoundedBlockingQueue<T> {

    void put(T item) throws InterruptedException;

    T take() throws InterruptedException;

    int size();

    int capacity();
}
