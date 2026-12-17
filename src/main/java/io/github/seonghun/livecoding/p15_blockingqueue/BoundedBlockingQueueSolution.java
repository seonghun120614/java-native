package io.github.seonghun.livecoding.p15_blockingqueue;

import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBlockingQueueSolution<T> implements BoundedBlockingQueue<T> {

    private final Object[] items;
    private int head;      // 다음에 꺼낼 위치
    private int tail;      // 다음에 넣을 위치
    private int count;     // 현재 원소 수

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();    // 생산자가 기다리는 곳
    private final Condition notEmpty = lock.newCondition();   // 소비자가 기다리는 곳

    public BoundedBlockingQueueSolution(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        items = new Object[capacity];
    }

    @Override
    public void put(T item) throws InterruptedException {
        Objects.requireNonNull(item);                 // 락 잡기 전에 검사
        lock.lockInterruptibly();
        try {
            while (count == items.length) {           // if가 아니라 while
                notFull.await();
            }
            items[tail] = item;
            tail = (tail + 1) % items.length;
            count++;
            notEmpty.signal();                        // 기다리는 소비자 한 명 깨우기
        } finally {
            lock.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) {
                notEmpty.await();
            }
            T item = (T) items[head];
            items[head] = null;                       // 참조를 끊어서 메모리 누수 방지
            head = (head + 1) % items.length;
            count--;
            notFull.signal();                         // 기다리는 생산자 한 명 깨우기
            return item;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int size() {
        lock.lock();
        try {
            return count;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int capacity() {
        return items.length;
    }
}