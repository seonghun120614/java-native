package io.github.seonghun.livecoding.p08_median;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[08] 스트림의 중앙값")
class MedianFinderTest {

    private final MedianFinder sut = new MedianFinderSolution();

    private static double medianOf(List<Integer> sorted) {
        int n = sorted.size();
        if (n % 2 == 1) return sorted.get(n / 2);
        return ((long) sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            sut.addNum(1);
            assertEquals(1.0, sut.findMedian());
            sut.addNum(2);
            assertEquals(1.5, sut.findMedian());
            sut.addNum(3);
            assertEquals(2.0, sut.findMedian());
        }

        @Test
        void unsortedInput() {
            for (int x : new int[]{5, 15, 1, 3}) sut.addNum(x);
            assertEquals(4.0, sut.findMedian()); // 1 3 5 15
            sut.addNum(8);
            assertEquals(5.0, sut.findMedian()); // 1 3 5 8 15
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("비어 있으면 NoSuchElementException")
        void empty() {
            assertThrows(NoSuchElementException.class, sut::findMedian);
        }

        @Test
        @DisplayName("평균 계산 오버플로우: MAX, MAX")
        void overflowMax() {
            sut.addNum(Integer.MAX_VALUE);
            sut.addNum(Integer.MAX_VALUE);
            assertEquals((double) Integer.MAX_VALUE, sut.findMedian());
        }

        @Test
        @DisplayName("평균 계산 오버플로우: MIN, MIN / MIN, MAX")
        void overflowMin() {
            sut.addNum(Integer.MIN_VALUE);
            sut.addNum(Integer.MIN_VALUE);
            assertEquals((double) Integer.MIN_VALUE, sut.findMedian());
            MedianFinder other = new MedianFinderSolution();
            other.addNum(Integer.MIN_VALUE);
            other.addNum(Integer.MAX_VALUE);
            assertEquals(-0.5, other.findMedian());
        }

        @Test
        @DisplayName("홀수 평균은 .5 로 (정수 나눗셈 금지)")
        void halfValues() {
            sut.addNum(-3);
            sut.addNum(-2);
            assertEquals(-2.5, sut.findMedian());
        }

        @Test
        @DisplayName("같은 값 반복, 단조 증가/감소")
        void monotonic() {
            for (int i = 0; i < 100; i++) sut.addNum(7);
            assertEquals(7.0, sut.findMedian());
            MedianFinder inc = new MedianFinderSolution();
            MedianFinder dec = new MedianFinderSolution();
            for (int i = 1; i <= 101; i++) {
                inc.addNum(i);
                dec.addNum(102 - i);
            }
            assertEquals(51.0, inc.findMedian());
            assertEquals(51.0, dec.findMedian());
        }

        @Test
        @DisplayName("랜덤 — 정렬 리스트와 비교")
        void randomAgainstModel() {
            Random r = new Random(8);
            List<Integer> model = new ArrayList<>();
            for (int i = 0; i < 2000; i++) {
                int x = r.nextInt(-100, 100);
                sut.addNum(x);
                int pos = Collections.binarySearch(model, x);
                model.add(pos < 0 ? -pos - 1 : pos, x);
                assertEquals(medianOf(model), sut.findMedian(), 1e-9);
            }
        }
    }

    @Nested
    @DisplayName("성능")
    class Performance {
        @Test
        @DisplayName("addNum + findMedian 1,000,000번 — 매번 정렬/삽입정렬이면 시간 초과")
        void alternating() {
            Random r = new Random(88);
            int[] xs = r.ints(1_000_000).toArray();
            double last = Perf.within(2500, "addNum O(log n), findMedian O(1)", () -> {
                double m = 0;
                for (int x : xs) {
                    sut.addNum(x);
                    m = sut.findMedian();
                }
                return m;
            });
            int[] sorted = xs.clone();
            java.util.Arrays.sort(sorted);
            assertEquals(((long) sorted[499_999] + sorted[500_000]) / 2.0, last);
        }
    }
}
