package io.github.seonghun.livecoding.p13_hashmap;

import java.util.Objects;

public class SimpleHashMapSolution<K, V> implements SimpleHashMap<K, V> {

    private static final int INITIAL_CAPACITY = 16;      // 항상 2의 거듭제곱
    private static final double LOAD_FACTOR = 0.75;

    private static class Node<K, V> {
        final K key;
        final int hash;                                   // 다시 계산하지 않도록 저장
        V value;
        Node<K, V> next;

        Node(K key, int hash, V value, Node<K, V> next) {
            this.key = key;
            this.hash = hash;
            this.value = value;
            this.next = next;
        }
    }

    private Node<K, V>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public SimpleHashMapSolution() {
        table = (Node<K, V>[]) new Node[INITIAL_CAPACITY];
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(key);
        int h = hash(key);
        int idx = indexFor(h, table.length);

        for (Node<K, V> n = table[idx]; n != null; n = n.next) {
            if (n.hash == h && n.key.equals(key)) {       // 이미 있는 키: 값만 교체
                V old = n.value;
                n.value = value;
                return old;
            }
        }

        table[idx] = new Node<>(key, h, value, table[idx]);   // 새 노드를 리스트 맨 앞에
        if (++size > table.length * LOAD_FACTOR) resize();
        return null;
    }

    @Override
    public V get(K key) {
        Node<K, V> node = findNode(key);
        return node == null ? null : node.value;
    }

    @Override
    public V remove(K key) {
        Objects.requireNonNull(key);
        int h = hash(key);
        int idx = indexFor(h, table.length);

        Node<K, V> prev = null;
        for (Node<K, V> n = table[idx]; n != null; prev = n, n = n.next) {
            if (n.hash == h && n.key.equals(key)) {
                if (prev == null) table[idx] = n.next;    // 맨 앞 노드 제거
                else prev.next = n.next;
                size--;
                return n.value;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(K key) {
        return findNode(key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    private Node<K, V> findNode(K key) {
        Objects.requireNonNull(key);
        int h = hash(key);
        for (Node<K, V> n = table[indexFor(h, table.length)]; n != null; n = n.next) {
            if (n.hash == h && n.key.equals(key)) return n;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] bigger = (Node<K, V>[]) new Node[table.length * 2];

        for (Node<K, V> head : table) {
            Node<K, V> n = head;
            while (n != null) {
                Node<K, V> next = n.next;                 // 옮기기 전에 다음 노드를 저장
                int idx = indexFor(n.hash, bigger.length);
                n.next = bigger[idx];
                bigger[idx] = n;
                n = next;
            }
        }
        table = bigger;
    }

    private static int hash(Object key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);                            // 상위 비트를 섞어 충돌을 줄임
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);                       // 음수여도 항상 0 이상
    }
}