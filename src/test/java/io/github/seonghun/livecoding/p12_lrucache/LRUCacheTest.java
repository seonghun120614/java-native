package io.github.seonghun.livecoding.p12_lrucache;

import io.github.seonghun.livecoding.support.Perf;
import io.github.seonghun.livecoding.support.Reflect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[12] LRU 캐시")
class LRUCacheTest {

    private static <K, V> LRUCache<K, V> newCache(int capacity) {
        return new LRUCacheSolution<>(capacity);
    }

    /** 검증용 모델 (테스트에서만 LinkedHashMap 사용). */
    private static final class Model<K, V> extends LinkedHashMap<K, V> {
        private final int cap;

        Model(int cap) {
            super(16, 0.75f, true);
            this.cap = cap;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > cap;
        }
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            LRUCache<Integer, String> c = newCache(2);
            c.put(1, "a");
            c.put(2, "b");
            assertEquals("a", c.get(1));
            c.put(3, "c"); // 2 제거
            assertNull(c.get(2));
            assertEquals("a", c.get(1));
            assertEquals("c", c.get(3));
            assertEquals(2, c.size());
            assertEquals(2, c.capacity());
        }

        @Test
        void evictsOldestWithoutAccess() {
            LRUCache<String, Integer> c = newCache(3);
            c.put("a", 1);
            c.put("b", 2);
            c.put("c", 3);
            c.put("d", 4);
            assertNull(c.get("a"));
            assertEquals(2, c.get("b"));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("capacity <= 0 은 IllegalArgumentException")
        void invalidCapacity() {
            assertThrows(IllegalArgumentException.class, () -> newCache(0));
            assertThrows(IllegalArgumentException.class, () -> newCache(-1));
        }

        @Test
        @DisplayName("capacity = 1")
        void capacityOne() {
            LRUCache<Integer, Integer> c = newCache(1);
            c.put(1, 1);
            c.put(2, 2);
            assertNull(c.get(1));
            assertEquals(2, c.get(2));
            assertEquals(1, c.size());
        }

        @Test
        @DisplayName("기존 키 put 은 값 갱신 + 최근 사용, 크기는 그대로")
        void updateExisting() {
            LRUCache<Integer, String> c = newCache(2);
            c.put(1, "a");
            c.put(2, "b");
            c.put(1, "A"); // 1 이 최근
            assertEquals(2, c.size());
            c.put(3, "c"); // 2 제거
            assertNull(c.get(2));
            assertEquals("A", c.get(1));
        }

        @Test
        @DisplayName("없는 키 get 은 null 이고 순서에 영향 없음")
        void missDoesNotAffect() {
            LRUCache<Integer, String> c = newCache(2);
            c.put(1, "a");
            c.put(2, "b");
            assertNull(c.get(99));
            c.put(3, "c");
            assertNull(c.get(1));
            assertEquals(2, c.size());
        }

        @Test
        @DisplayName("가득 찬 상태에서 기존 키 put 은 아무것도 제거하지 않음")
        void putExistingWhenFull() {
            LRUCache<Integer, Integer> c = newCache(2);
            c.put(1, 1);
            c.put(2, 2);
            c.put(2, 20);
            assertEquals(1, c.get(1));
            assertEquals(20, c.get(2));
        }

        @Test
        @DisplayName("LinkedHashMap 사용 금지")
        void noLinkedHashMap() {
            LRUCache<Integer, Integer> c = newCache(4);
            c.put(1, 1);
            assertFalse(c instanceof LinkedHashMap, "LinkedHashMap 상속 금지");
            Reflect.assertNoFieldValue(c, v -> v instanceof LinkedHashMap, "LinkedHashMap 사용 금지");
        }

        @Test
        @DisplayName("랜덤 연산 — 모델과 비교")
        void randomAgainstModel() {
            Random r = new Random(12);
            for (int cap : new int[]{1, 2, 3, 7, 50}) {
                LRUCache<Integer, Integer> c = newCache(cap);
                Model<Integer, Integer> m = new Model<>(cap);
                for (int t = 0; t < 20_000; t++) {
                    int k = r.nextInt(cap * 2 + 1);
                    if (r.nextBoolean()) {
                        int v = r.nextInt();
                        c.put(k, v);
                        m.put(k, v);
                    } else {
                        assertEquals(m.get(k), c.get(k), "cap=" + cap + ", step=" + t + ", key=" + k);
                    }
                    assertEquals(m.size(), c.size());
                }
            }
        }
    }

    @Nested
    @DisplayName("성능")
    class Performance {
        @Test
        @DisplayName("capacity 100,000 에 연산 2,000,000번 — 리스트 탐색/삭제가 O(n) 이면 시간 초과")
        void large() {
            int cap = 100_000;
            LRUCache<Integer, Integer> c = newCache(cap);
            Random r = new Random(1212);
            int[] keys = r.ints(2_000_000, 0, 200_000).toArray();
            long hits = Perf.within(2500, "O(1) per op", () -> {
                long h = 0;
                for (int i = 0; i < keys.length; i++) {
                    if ((i & 1) == 0) c.put(keys[i], i);
                    else if (c.get(keys[i]) != null) h++;
                }
                return h;
            });
            Model<Integer, Integer> m = new Model<>(cap);
            long expected = 0;
            for (int i = 0; i < keys.length; i++) {
                if ((i & 1) == 0) m.put(keys[i], i);
                else if (m.get(keys[i]) != null) expected++;
            }
            assertEquals(expected, hits);
            assertEquals(cap, c.size());
        }
    }
}
