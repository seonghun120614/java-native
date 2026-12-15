package io.github.seonghun.livecoding.p10_courseschedule;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[10] 수강 순서 (위상 정렬)")
class CourseScheduleTest {

    private final CourseSchedule sut = new CourseScheduleSolution();

    private static void assertValidOrder(int n, int[][] pre, int[] order) {
        assertNotNull(order);
        assertEquals(n, order.length, "모든 과목이 포함되어야 함");
        int[] pos = new int[n];
        Arrays.fill(pos, -1);
        for (int i = 0; i < n; i++) {
            int c = order[i];
            assertTrue(0 <= c && c < n, "범위 밖 과목 번호: " + c);
            assertEquals(-1, pos[c], "중복 과목: " + c);
            pos[c] = i;
        }
        for (int[] e : pre) {
            assertTrue(pos[e[1]] < pos[e[0]], e[1] + " 은(는) " + e[0] + " 보다 먼저 와야 함");
        }
    }

    /** O(n^2) 단순 판별: 진입 차수 0 인 노드를 반복적으로 제거. */
    private static boolean feasible(int n, int[][] pre) {
        boolean[] removed = new boolean[n];
        for (int round = 0; round < n; round++) {
            int pick = -1;
            outer:
            for (int v = 0; v < n; v++) {
                if (removed[v]) continue;
                for (int[] e : pre) if (e[0] == v && !removed[e[1]]) continue outer;
                pick = v;
                break;
            }
            if (pick < 0) return false;
            removed[pick] = true;
        }
        return true;
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            int[][] pre = {{1, 0}, {2, 0}, {3, 1}, {3, 2}};
            assertValidOrder(4, pre, sut.findOrder(4, pre));
        }

        @Test
        void simpleCycle() {
            assertEquals(0, sut.findOrder(2, new int[][]{{1, 0}, {0, 1}}).length);
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("선수 관계 없음 / 과목 1개")
        void noEdges() {
            assertValidOrder(1, new int[0][], sut.findOrder(1, new int[0][]));
            assertValidOrder(5, new int[0][], sut.findOrder(5, new int[0][]));
        }

        @Test
        @DisplayName("자기 자신이 선수 과목")
        void selfLoop() {
            assertEquals(0, sut.findOrder(3, new int[][]{{1, 0}, {2, 2}}).length);
        }

        @Test
        @DisplayName("중복 선수 관계 — 진입 차수 계산이 꼬이면 안 됨")
        void duplicateEdges() {
            int[][] pre = {{1, 0}, {1, 0}, {1, 0}, {2, 1}};
            assertValidOrder(3, pre, sut.findOrder(3, pre));
        }

        @Test
        @DisplayName("연결되지 않은 여러 컴포넌트, 그 중 하나에만 사이클")
        void disconnected() {
            int[][] ok = {{1, 0}, {3, 2}, {5, 4}};
            assertValidOrder(6, ok, sut.findOrder(6, ok));
            int[][] bad = {{1, 0}, {3, 2}, {4, 5}, {5, 6}, {6, 4}};
            assertEquals(0, sut.findOrder(7, bad).length);
        }

        @Test
        @DisplayName("다이아몬드 (사이클 아님) — visited 하나로 사이클 판정하면 오답")
        void diamondIsNotCycle() {
            int[][] pre = {{1, 0}, {2, 0}, {3, 1}, {3, 2}, {4, 3}, {4, 0}};
            assertValidOrder(5, pre, sut.findOrder(5, pre));
        }

        @Test
        @DisplayName("랜덤 — 단순 판별과 비교")
        void randomAgainstOracle() {
            Random r = new Random(10);
            for (int t = 0; t < 1500; t++) {
                int n = 1 + r.nextInt(8);
                int m = r.nextInt(12);
                int[][] pre = new int[m][];
                for (int i = 0; i < m; i++) pre[i] = new int[]{r.nextInt(n), r.nextInt(n)};
                int[] res = sut.findOrder(n, pre);
                if (feasible(n, pre)) assertValidOrder(n, pre, res);
                else assertEquals(0, res.length, "사이클이 있는데 " + Arrays.toString(res) + " 반환");
            }
        }
    }

    @Nested
    @DisplayName("성능 (V = 200,000)")
    class Performance {
        @Test
        @DisplayName("길이 200,000 일직선 — 재귀 DFS 는 StackOverflowError")
        void longChain() {
            int n = 200_000;
            int[][] pre = new int[n - 1][];
            for (int i = 1; i < n; i++) pre[i - 1] = new int[]{i, i - 1};
            int[] res = Perf.within(2000, "O(V+E), 재귀 없이", () -> sut.findOrder(n, pre));
            assertValidOrder(n, pre, res);
        }

        @Test
        @DisplayName("일직선 끝에 사이클")
        void longChainWithCycle() {
            int n = 200_000;
            int[][] pre = new int[n][];
            for (int i = 1; i < n; i++) pre[i - 1] = new int[]{i, i - 1};
            pre[n - 1] = new int[]{0, n - 1};
            int[] res = Perf.within(2000, "O(V+E)", () -> sut.findOrder(n, pre));
            assertEquals(0, res.length);
        }

        @Test
        @DisplayName("랜덤 DAG, 간선 1,000,000개 — O(V·E) 면 시간 초과")
        void randomDag() {
            int n = 200_000, m = 1_000_000;
            Random r = new Random(1010);
            int[] perm = new int[n];
            for (int i = 0; i < n; i++) perm[i] = i;
            for (int i = n - 1; i > 0; i--) {
                int j = r.nextInt(i + 1);
                int tmp = perm[i]; perm[i] = perm[j]; perm[j] = tmp;
            }
            int[][] pre = new int[m][];
            for (int i = 0; i < m; i++) {
                int a = r.nextInt(n), b = r.nextInt(n);
                if (a == b) b = (b + 1) % n;
                int lo = Math.min(a, b), hi = Math.max(a, b);
                pre[i] = new int[]{perm[hi], perm[lo]};
            }
            int[] res = Perf.within(3000, "O(V+E)", () -> sut.findOrder(n, pre));
            assertValidOrder(n, pre, res);
        }
    }
}
