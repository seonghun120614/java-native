package io.github.seonghun.livecoding.p11_shortestpath;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[11] 최단 거리 (Dijkstra)")
class ShortestPathTest {

    private final ShortestPath sut = new ShortestPathSolution();

    private static final long INF = Long.MAX_VALUE / 4;

    /** Floyd–Warshall (작은 입력 전용). */
    private static long[] floyd(int n, int[][] edges, int src) {
        long[][] d = new long[n][n];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : edges) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
        long[] res = new long[n];
        for (int v = 0; v < n; v++) res[v] = d[src][v] >= INF ? -1 : d[src][v];
        return res;
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            int[][] edges = {{0, 1, 4}, {0, 2, 1}, {2, 1, 2}, {1, 3, 1}};
            assertArrayEquals(new long[]{0, 3, 1, 4}, sut.shortestDistances(4, edges, 0));
        }

        @Test
        @DisplayName("방향 그래프 — 역방향으로는 갈 수 없음")
        void directed() {
            int[][] edges = {{1, 0, 5}};
            assertArrayEquals(new long[]{0, -1}, sut.shortestDistances(2, edges, 0));
            assertArrayEquals(new long[]{5, 0}, sut.shortestDistances(2, edges, 1));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("정점 1개, 간선 없음")
        void single() {
            assertArrayEquals(new long[]{0}, sut.shortestDistances(1, new int[0][], 0));
        }

        @Test
        @DisplayName("도달 불가능한 정점은 -1")
        void unreachable() {
            int[][] edges = {{0, 1, 1}, {2, 3, 1}};
            assertArrayEquals(new long[]{0, 1, -1, -1}, sut.shortestDistances(4, edges, 0));
        }

        @Test
        @DisplayName("경로 합이 int 범위 초과")
        void overflow() {
            int n = 11;
            int[][] edges = new int[n - 1][];
            for (int i = 0; i < n - 1; i++) edges[i] = new int[]{i, i + 1, 1_000_000_000};
            long[] d = sut.shortestDistances(n, edges, 0);
            assertEquals(10_000_000_000L, d[10]);
        }

        @Test
        @DisplayName("평행 간선, 자기 루프, 0 가중치")
        void parallelSelfLoopZero() {
            int[][] edges = {{0, 1, 10}, {0, 1, 3}, {1, 1, 0}, {0, 0, 5}, {1, 2, 0}, {2, 1, 0}};
            assertArrayEquals(new long[]{0, 3, 3}, sut.shortestDistances(3, edges, 0));
        }

        @Test
        @DisplayName("간선 수는 적지만 더 짧은 경로 (BFS 로 풀면 틀림)")
        void moreHopsShorter() {
            int[][] edges = {{0, 3, 100}, {0, 1, 1}, {1, 2, 1}, {2, 3, 1}};
            assertEquals(3, sut.shortestDistances(4, edges, 0)[3]);
        }

        @Test
        @DisplayName("source 가 0 이 아닌 경우")
        void nonZeroSource() {
            int[][] edges = {{2, 0, 7}, {2, 1, 1}, {1, 0, 2}};
            assertArrayEquals(new long[]{3, 1, 0}, sut.shortestDistances(3, edges, 2));
        }

        @Test
        @DisplayName("랜덤 — Floyd–Warshall 과 비교")
        void randomAgainstFloyd() {
            Random r = new Random(11);
            for (int t = 0; t < 500; t++) {
                int n = 1 + r.nextInt(12);
                int m = r.nextInt(30);
                int[][] edges = new int[m][];
                for (int i = 0; i < m; i++)
                    edges[i] = new int[]{r.nextInt(n), r.nextInt(n), r.nextInt(5) == 0 ? 0 : r.nextInt(1, 20)};
                int src = r.nextInt(n);
                assertArrayEquals(floyd(n, edges, src), sut.shortestDistances(n, edges, src));
            }
        }
    }

    @Nested
    @DisplayName("성능 (V = 200,000, E = 1,000,000)")
    class Performance {
        @Test
        @DisplayName("랜덤 그래프 — O(V^2) / Bellman-Ford 면 시간 초과")
        void randomLarge() {
            int n = 200_000, m = 1_000_000;
            Random r = new Random(1111);
            int[][] edges = new int[m][];
            for (int i = 0; i < m; i++)
                edges[i] = new int[]{r.nextInt(n), r.nextInt(n), r.nextInt(1, 1_000_000_001)};
            long[] d = Perf.within(4000, "O((V+E) log V)", () -> sut.shortestDistances(n, edges, 0));
            certify(n, edges, 0, d);
        }

        /**
         * 양의 가중치에서 최단거리 인증:
         * (1) d[src] = 0, (2) 모든 간선에서 d[v] <= d[u] + w, (3) src 외의 도달 정점은 등호가 성립하는 간선이 존재,
         * (4) 도달 불가능 정점은 정확히 -1.
         */
        private void certify(int n, int[][] edges, int src, long[] d) {
            assertEquals(n, d.length);
            List<List<Integer>> adj = new ArrayList<>();
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int[] e : edges) adj.get(e[0]).add(e[1]);
            boolean[] reach = new boolean[n];
            ArrayDeque<Integer> q = new ArrayDeque<>();
            q.add(src);
            reach[src] = true;
            while (!q.isEmpty()) for (int v : adj.get(q.poll())) if (!reach[v]) { reach[v] = true; q.add(v); }

            assertEquals(0, d[src]);
            for (int v = 0; v < n; v++) assertEquals(reach[v], d[v] >= 0, "도달 가능 여부 불일치: " + v);
            boolean[] tight = new boolean[n];
            tight[src] = true;
            for (int[] e : edges) {
                if (!reach[e[0]]) continue;
                long via = d[e[0]] + e[2];
                assertTrue(d[e[1]] <= via, "더 짧은 경로가 존재: " + e[1]);
                if (d[e[1]] == via) tight[e[1]] = true;
            }
            for (int v = 0; v < n; v++) if (reach[v]) assertTrue(tight[v], "실제로 존재하지 않는 거리: " + v);
        }
    }
}
