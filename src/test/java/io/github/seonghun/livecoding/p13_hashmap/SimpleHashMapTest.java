package io.github.seonghun.livecoding.p13_hashmap;

import io.github.seonghun.livecoding.support.Perf;
import io.github.seonghun.livecoding.support.Reflect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[13] 해시맵 직접 구현")
class SimpleHashMapTest {

    private static <K, V> SimpleHashMap<K, V> newMap() {
        return new SimpleHashMapSolution<>();
    }

    /** hashCode 를 마음대로 지정할 수 있는 키. */
    record Key(int id, int hash) {
        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && k.id == id;
        }
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void putGetRemove() {
            SimpleHashMap<String, Integer> m = newMap();
            assertTrue(m.isEmpty());
            assertNull(m.put("a", 1));
            assertNull(m.put("b", 2));
            assertEquals(1, m.get("a"));
            assertEquals(2, m.get("b"));
            assertNull(m.get("c"));
            assertTrue(m.containsKey("a"));
            assertFalse(m.containsKey("c"));
            assertEquals(2, m.size());
            assertEquals(1, m.remove("a"));
            assertNull(m.get("a"));
            assertEquals(1, m.size());
        }

        @Test
        @DisplayName("기존 키 put 은 이전 값 반환, size 그대로")
        void overwrite() {
            SimpleHashMap<String, Integer> m = newMap();
            m.put("k", 1);
            assertEquals(1, m.put("k", 2));
            assertEquals(2, m.get("k"));
            assertEquals(1, m.size());
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("== 가 아니라 equals 로 비교")
        void equalsNotIdentity() {
            SimpleHashMap<String, Integer> m = newMap();
            m.put(new String("hello"), 1);
            assertEquals(1, m.get(new String("hello")));
            assertTrue(m.containsKey(new String("hello")));
            assertEquals(1, m.remove(new String("hello")));
            assertEquals(0, m.size());
        }

        @Test
        @DisplayName("없는 키 remove 는 null, size 변화 없음")
        void removeMissing() {
            SimpleHashMap<Integer, Integer> m = newMap();
            m.put(1, 1);
            assertNull(m.remove(2));
            assertEquals(1, m.size());
            assertEquals(1, m.remove(1));
            assertNull(m.remove(1), "두 번 remove");
            assertEquals(0, m.size());
        }

        @Test
        @DisplayName("null 키는 NullPointerException")
        void nullKey() {
            SimpleHashMap<String, Integer> m = newMap();
            assertThrows(NullPointerException.class, () -> m.put(null, 1));
            assertThrows(NullPointerException.class, () -> m.get(null));
            assertThrows(NullPointerException.class, () -> m.remove(null));
            assertThrows(NullPointerException.class, () -> m.containsKey(null));
        }

        @Test
        @DisplayName("음수 hashCode, Integer.MIN_VALUE hashCode (Math.abs 함정)")
        void negativeHash() {
            SimpleHashMap<Key, String> m = newMap();
            Key a = new Key(1, -17), b = new Key(2, Integer.MIN_VALUE), c = new Key(3, -1);
            m.put(a, "a");
            m.put(b, "b");
            m.put(c, "c");
            assertEquals("a", m.get(a));
            assertEquals("b", m.get(b));
            assertEquals("c", m.get(c));
            assertEquals("b", m.remove(b));
        }

        @Test
        @DisplayName("모든 키의 hashCode 가 같음 (충돌 체인) — 중간/처음/끝 삭제")
        void allCollide() {
            SimpleHashMap<Key, Integer> m = newMap();
            for (int i = 0; i < 100; i++) m.put(new Key(i, 42), i);
            assertEquals(100, m.size());
            for (int i = 0; i < 100; i++) assertEquals(i, m.get(new Key(i, 42)));
            assertEquals(50, m.remove(new Key(50, 42)));
            assertEquals(0, m.remove(new Key(0, 42)));
            assertEquals(99, m.remove(new Key(99, 42)));
            assertEquals(97, m.size());
            assertNull(m.get(new Key(50, 42)));
            assertEquals(51, m.get(new Key(51, 42)));
            assertEquals(1, m.get(new Key(1, 42)));
            assertEquals(98, m.get(new Key(98, 42)));
        }

        @Test
        @DisplayName("resize 이후에도 모든 키 보존")
        void resizeKeepsEntries() {
            SimpleHashMap<Integer, Integer> m = newMap();
            for (int i = -5000; i < 5000; i++) m.put(i, i * 2);
            assertEquals(10_000, m.size());
            for (int i = -5000; i < 5000; i++) assertEquals(i * 2, m.get(i), "key " + i);
        }

        @Test
        @DisplayName("remove 후 다시 put")
        void reinsert() {
            SimpleHashMap<Integer, String> m = newMap();
            m.put(1, "a");
            m.remove(1);
            assertNull(m.put(1, "b"));
            assertEquals("b", m.get(1));
            assertEquals(1, m.size());
        }

        @Test
        @DisplayName("java.util.Map 구현체 사용 금지")
        void noJdkMap() {
            SimpleHashMap<Integer, Integer> m = newMap();
            m.put(1, 1);
            assertFalse(m instanceof Map, "java.util.Map 상속/구현 금지");
            Reflect.assertNoFieldValue(m, v -> v instanceof Map, "java.util.Map 사용 금지");
        }

        @Test
        @DisplayName("랜덤 연산 — java.util.HashMap 과 비교 (충돌 많은 키 포함)")
        void randomAgainstModel() {
            Random r = new Random(13);
            SimpleHashMap<Key, Integer> m = newMap();
            Map<Key, Integer> model = new HashMap<>();
            for (int t = 0; t < 100_000; t++) {
                int id = r.nextInt(500);
                Key k = new Key(id, id % 7 == 0 ? 7 : id * 31 - 1000);
                switch (r.nextInt(4)) {
                    case 0, 1 -> {
                        int v = r.nextInt();
                        assertEquals(model.put(k, v), m.put(k, v));
                    }
                    case 2 -> assertEquals(model.remove(k), m.remove(k));
                    default -> {
                        assertEquals(model.get(k), m.get(k));
                        assertEquals(model.containsKey(k), m.containsKey(k));
                    }
                }
                assertEquals(model.size(), m.size());
            }
        }
    }

    @Nested
    @DisplayName("성능")
    class Performance {
        @Test
        @DisplayName("1,000,000개 put/get/remove — resize 가 없으면 시간 초과")
        void million() {
            int n = 1_000_000;
            Integer[] keys = new Integer[n];
            for (int i = 0; i < n; i++) keys[i] = i * 7 - 3_000_000;
            Perf.within(3000, "평균 O(1)", () -> {
                SimpleHashMap<Integer, Integer> m = newMap();
                for (int i = 0; i < n; i++) m.put(keys[i], i);
                assertEquals(n, m.size());
                for (int i = 0; i < n; i++) assertEquals(i, m.get(keys[i]));
                for (int i = 0; i < n; i += 2) m.remove(keys[i]);
                assertEquals(n / 2, m.size());
                for (int i = 1; i < n; i += 2) assertTrue(m.containsKey(keys[i]));
            });
        }

        @Test
        @DisplayName("[심화] 하위 16비트가 전부 0 인 키 50,000개 — hash 를 섞지 않고 & (cap-1) 만 쓰면 한 버킷에 몰림")
        void lowBitsCollide() {
            int n = 50_000;
            Integer[] keys = new Integer[n];
            for (int i = 0; i < n; i++) keys[i] = i << 16;
            Perf.within(1500, "평균 O(1) — 힌트: java.util.HashMap.hash() 의 h ^ (h >>> 16)", () -> {
                SimpleHashMap<Integer, Integer> m = newMap();
                for (int i = 0; i < n; i++) m.put(keys[i], i);
                for (int i = 0; i < n; i++) assertEquals(i, m.get(keys[i]));
            });
        }
    }
}
