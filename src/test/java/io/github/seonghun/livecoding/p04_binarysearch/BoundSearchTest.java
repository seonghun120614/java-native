package io.github.seonghun.livecoding.p04_binarysearch;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[04] Lower / Upper Bound")
class BoundSearchTest {

    private final BoundSearch sut = new BoundSearchSolution();

    private static int bruteLower(int[] a, int t) {
        for (int i = 0; i < a.length; i++) if (a[i] >= t) return i;
        return a.length;
    }

    private static int bruteUpper(int[] a, int t) {
        for (int i = 0; i < a.length; i++) if (a[i] > t) return i;
        return a.length;
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        final int[] a = {1, 2, 2, 2, 5};

        @Test
        void example() {
            assertEquals(1, sut.lowerBound(a, 2));
            assertEquals(4, sut.upperBound(a, 2));
            assertEquals(3, sut.count(a, 2));
            assertEquals(4, sut.lowerBound(a, 3));
            assertEquals(4, sut.upperBound(a, 3));
            assertEquals(0, sut.count(a, 3));
        }

        @Test
        void outOfRange() {
            assertEquals(0, sut.lowerBound(a, 0));
            assertEquals(0, sut.upperBound(a, 0));
            assertEquals(5, sut.lowerBound(a, 9));
            assertEquals(5, sut.upperBound(a, 9));
            assertEquals(4, sut.lowerBound(a, 5));
            assertEquals(5, sut.upperBound(a, 5));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 배열")
        void empty() {
            int[] a = {};
            assertEquals(0, sut.lowerBound(a, 1));
            assertEquals(0, sut.upperBound(a, 1));
            assertEquals(0, sut.count(a, 1));
        }

        @Test
        @DisplayName("원소 1개")
        void single() {
            int[] a = {7};
            assertEquals(0, sut.lowerBound(a, 7));
            assertEquals(1, sut.upperBound(a, 7));
            assertEquals(1, sut.lowerBound(a, 8));
            assertEquals(0, sut.upperBound(a, 6));
        }

        @Test
        @DisplayName("모든 원소가 같음")
        void allSame() {
            int[] a = new int[1000];
            Arrays.fill(a, 4);
            assertEquals(0, sut.lowerBound(a, 4));
            assertEquals(1000, sut.upperBound(a, 4));
            assertEquals(1000, sut.count(a, 4));
        }

        @Test
        @DisplayName("int 경계값 (target + 1 같은 계산 시 오버플로우 주의)")
        void extremes() {
            int[] a = {Integer.MIN_VALUE, Integer.MIN_VALUE, 0, Integer.MAX_VALUE, Integer.MAX_VALUE};
            assertEquals(0, sut.lowerBound(a, Integer.MIN_VALUE));
            assertEquals(2, sut.upperBound(a, Integer.MIN_VALUE));
            assertEquals(3, sut.lowerBound(a, Integer.MAX_VALUE));
            assertEquals(5, sut.upperBound(a, Integer.MAX_VALUE));
            assertEquals(2, sut.count(a, Integer.MAX_VALUE));
            assertEquals(2, sut.count(a, Integer.MIN_VALUE));
        }

        @Test
        @DisplayName("랜덤 소규모 — 선형 탐색과 비교")
        void randomAgainstBruteForce() {
            Random r = new Random(4);
            for (int t = 0; t < 3000; t++) {
                int[] a = r.ints(r.nextInt(20), -5, 6).sorted().toArray();
                int target = r.nextInt(-7, 8);
                String msg = Arrays.toString(a) + ", target=" + target;
                assertEquals(bruteLower(a, target), sut.lowerBound(a, target), "lowerBound " + msg);
                assertEquals(bruteUpper(a, target), sut.upperBound(a, target), "upperBound " + msg);
                assertEquals(bruteUpper(a, target) - bruteLower(a, target), sut.count(a, target), "count " + msg);
            }
        }
    }

    @Nested
    @DisplayName("성능")
    class Performance {
        @Test
        @DisplayName("길이 1,000,000 배열에 쿼리 1,000,000번 — 선형 탐색이면 시간 초과")
        void manyQueries() {
            Random r = new Random(44);
            int[] a = r.ints(1_000_000, -1_000_000, 1_000_000).sorted().toArray();
            int[] queries = r.ints(1_000_000, -1_100_000, 1_100_000).toArray();
            long checksum = Perf.within(2000, "O(log n) per query", () -> {
                long s = 0;
                for (int q : queries) s += sut.lowerBound(a, q) + sut.count(a, q);
                return s;
            });
            long expected = 0;
            for (int q : queries) {
                int lo = lowerByJdk(a, q), hi = lowerByJdk(a, q + 1L);
                expected += lo + (hi - lo);
            }
            assertEquals(expected, checksum);
        }

        private static int lowerByJdk(int[] a, long t) {
            if (t > Integer.MAX_VALUE) return a.length;
            int i = Arrays.binarySearch(a, (int) t);
            if (i < 0) return -i - 1;
            while (i > 0 && a[i - 1] == t) i--;
            return i;
        }
    }
}
