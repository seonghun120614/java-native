package io.github.seonghun.livecoding.p03_minstack;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[03] Min Stack")
class MinStackTest {

    private final MinStack sut = new MinStackSolution();

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            sut.push(5);
            sut.push(3);
            sut.push(3);
            sut.push(7);
            assertEquals(4, sut.size());
            assertEquals(3, sut.getMin());
            assertEquals(7, sut.pop());
            assertEquals(3, sut.pop());
            assertEquals(3, sut.getMin(), "중복된 최솟값 하나를 pop 해도 다른 하나가 남아 있음");
            assertEquals(3, sut.pop());
            assertEquals(5, sut.getMin());
            assertEquals(5, sut.top());
            assertEquals(1, sut.size());
        }

        @Test
        void topDoesNotRemove() {
            sut.push(1);
            assertEquals(1, sut.top());
            assertEquals(1, sut.top());
            assertEquals(1, sut.size());
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 스택 연산은 NoSuchElementException")
        void emptyThrows() {
            assertTrue(sut.isEmpty());
            assertThrows(NoSuchElementException.class, sut::pop);
            assertThrows(NoSuchElementException.class, sut::top);
            assertThrows(NoSuchElementException.class, sut::getMin);
        }

        @Test
        @DisplayName("다 비운 뒤에도 빈 스택처럼 동작")
        void emptyAfterDrain() {
            sut.push(1);
            sut.pop();
            assertTrue(sut.isEmpty());
            assertThrows(NoSuchElementException.class, sut::getMin);
            sut.push(9);
            assertEquals(9, sut.getMin());
        }

        @Test
        @DisplayName("int 경계값")
        void extremes() {
            sut.push(Integer.MAX_VALUE);
            sut.push(Integer.MIN_VALUE);
            assertEquals(Integer.MIN_VALUE, sut.getMin());
            sut.pop();
            assertEquals(Integer.MAX_VALUE, sut.getMin());
        }

        @Test
        @DisplayName("내림차순 push 후 pop 하며 최솟값 복원")
        void descendingThenPop() {
            for (int i = 10; i >= 1; i--) sut.push(i);
            for (int i = 1; i <= 10; i++) {
                assertEquals(i, sut.getMin());
                sut.pop();
            }
        }

        @Test
        @DisplayName("랜덤 연산 — 단순 모델과 비교")
        void randomAgainstModel() {
            Random r = new Random(3);
            Deque<Integer> model = new ArrayDeque<>();
            for (int t = 0; t < 50_000; t++) {
                int op = r.nextInt(4);
                if (op <= 1 || model.isEmpty()) {
                    int x = r.nextInt(-50, 50);
                    sut.push(x);
                    model.push(x);
                } else if (op == 2) {
                    assertEquals(model.pop(), sut.pop());
                } else {
                    assertEquals(model.peek(), sut.top());
                }
                assertEquals(model.size(), sut.size());
                if (!model.isEmpty()) {
                    assertEquals(model.stream().mapToInt(Integer::intValue).min().getAsInt(), sut.getMin());
                }
            }
        }
    }

    @Nested
    @DisplayName("성능")
    class Performance {
        @Test
        @DisplayName("원소 200,000개 상태에서 getMin 200,000번 — O(n) 스캔이면 시간 초과")
        void getMinIsConstant() {
            Perf.within(1500, "O(1) per op", () -> {
                for (int i = 0; i < 200_000; i++) sut.push(1_000_000 + i);
                long sum = 0;
                for (int i = 0; i < 200_000; i++) {
                    sut.push(i);
                    sum += sut.getMin();
                    sut.pop();
                }
                assertEquals(199_999L * 200_000 / 2, sum);
            });
        }

        @Test
        @DisplayName("push/pop 2,000,000번")
        void manyOps() {
            Perf.within(1500, "O(1) per op", () -> {
                for (int i = 0; i < 2_000_000; i++) sut.push(i % 1000);
                for (int i = 0; i < 2_000_000; i++) sut.pop();
                assertTrue(sut.isEmpty());
            });
        }
    }
}
