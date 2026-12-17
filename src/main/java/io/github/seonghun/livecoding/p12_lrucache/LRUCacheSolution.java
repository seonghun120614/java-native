package io.github.seonghun.livecoding.p12_lrucache;

import java.util.HashMap;
import java.util.Map;

public class LRUCacheSolution<K, V> implements LRUCache<K, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev, next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null);   // 최근 쪽 센티넬
    private final Node<K, V> tail = new Node<>(null, null);   // 오래된 쪽 센티넬

    public LRUCacheSolution(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    @Override
    public V get(K key) {
        Node<K, V> node = map.get(key);
        if (node == null) return null;
        moveToFront(node);                  // 방금 썼으니 최근으로
        return node.value;
    }

    @Override
    public void put(K key, V value) {
        Node<K, V> node = map.get(key);
        if (node != null) {                 // 이미 있는 키: 값 갱신 + 최근으로
            node.value = value;
            moveToFront(node);
            return;
        }

        if (map.size() == capacity) {       // 꽉 참: 가장 오래된 것 제거
            Node<K, V> lru = tail.prev;
            remove(lru);
            map.remove(lru.key);
        }

        node = new Node<>(key, value);
        map.put(key, node);
        addToFront(node);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }

    private void moveToFront(Node<K, V> node) {
        remove(node);
        addToFront(node);
    }

    private void remove(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void addToFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }
}