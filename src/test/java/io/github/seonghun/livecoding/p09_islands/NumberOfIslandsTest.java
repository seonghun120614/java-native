package io.github.seonghun.livecoding.p09_islands;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[09] 섬의 개수")
class NumberOfIslandsTest {

    private final NumberOfIslands sut = new NumberOfIslandsSolution();

    private static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    private static char[][] deepCopy(char[][] g) {
        char[][] c = new char[g.length][];
        for (int i = 0; i < g.length; i++) c[i] = g[i].clone();
        return c;
    }

    private int countAndCheckUnchanged(char[][] g) {
        char[][] copy = deepCopy(g);
        int res = sut.countIslands(g);
        assertTrue(Arrays.deepEquals(copy, g), "입력 grid 가 변경됨");
        return res;
    }

    /** Union-Find 브루트포스. */
    private static int oracle(char[][] g) {
        int R = g.length, C = R == 0 ? 0 : g[0].length;
        int[] p = new int[R * C];
        for (int i = 0; i < p.length; i++) p[i] = i;
        int count = 0;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (g[r][c] == '1') count++;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                if (g[r][c] != '1') continue;
                if (r + 1 < R && g[r + 1][c] == '1' && union(p, r * C + c, (r + 1) * C + c)) count--;
                if (c + 1 < C && g[r][c + 1] == '1' && union(p, r * C + c, r * C + c + 1)) count--;
            }
        return count;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) x = p[x] = p[p[x]];
        return x;
    }

    private static boolean union(int[] p, int a, int b) {
        a = find(p, a);
        b = find(p, b);
        if (a == b) return false;
        p[a] = b;
        return true;
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            assertEquals(3, countAndCheckUnchanged(grid("11000", "11000", "00100", "00011")));
        }

        @Test
        void oneBigIsland() {
            assertEquals(1, countAndCheckUnchanged(grid("11110", "11010", "11000", "00000")));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("행 0개 / 열 0개")
        void emptyGrid() {
            assertEquals(0, sut.countIslands(new char[0][0]));
            assertEquals(0, sut.countIslands(new char[3][0]));
        }

        @Test
        @DisplayName("1x1")
        void single() {
            assertEquals(1, countAndCheckUnchanged(grid("1")));
            assertEquals(0, countAndCheckUnchanged(grid("0")));
        }

        @Test
        @DisplayName("대각선은 연결이 아님")
        void diagonal() {
            assertEquals(3, countAndCheckUnchanged(grid("100", "010", "001")));
        }

        @Test
        @DisplayName("한 줄 (1 x N, N x 1)")
        void lines() {
            assertEquals(3, countAndCheckUnchanged(grid("1011001")));
            assertEquals(2, countAndCheckUnchanged(grid("1", "1", "0", "1")));
        }

        @Test
        @DisplayName("U 자 / 나선 — 한 방향으로만 탐색하면 틀림")
        void uShape() {
            assertEquals(1, countAndCheckUnchanged(grid("101", "101", "111")));
            assertEquals(1, countAndCheckUnchanged(grid(
                    "11111",
                    "00001",
                    "11101",
                    "10001",
                    "11111")));
        }

        @Test
        @DisplayName("랜덤 — Union-Find 와 비교")
        void randomAgainstOracle() {
            Random r = new Random(9);
            for (int t = 0; t < 1000; t++) {
                int R = 1 + r.nextInt(8), C = 1 + r.nextInt(8);
                char[][] g = new char[R][C];
                for (char[] row : g) for (int c = 0; c < C; c++) row[c] = r.nextInt(100) < 55 ? '1' : '0';
                assertEquals(oracle(g), countAndCheckUnchanged(g));
            }
        }
    }

    @Nested
    @DisplayName("성능 (2000 x 2000)")
    class Performance {
        @Test
        @DisplayName("전부 땅 — 재귀 DFS 는 StackOverflowError")
        void allLand() {
            char[][] g = new char[2000][2000];
            for (char[] row : g) Arrays.fill(row, '1');
            assertEquals(1, Perf.within(3000, "O(R×C), 재귀 없이", () -> countAndCheckUnchanged(g)));
        }

        @Test
        @DisplayName("지그재그 뱀 모양 — 매우 긴 경로")
        void snake() {
            int N = 2000;
            char[][] g = new char[N][N];
            for (int r = 0; r < N; r++) {
                Arrays.fill(g[r], r % 2 == 0 ? '1' : '0');
                if (r % 4 == 1) g[r][N - 1] = '1';
                if (r % 4 == 3) g[r][0] = '1';
            }
            assertEquals(1, Perf.within(3000, "O(R×C), 재귀 없이", () -> countAndCheckUnchanged(g)));
        }

        @Test
        @DisplayName("체스판 — 섬 2,000,000개")
        void checkerboard() {
            char[][] g = new char[2000][2000];
            for (int r = 0; r < 2000; r++)
                for (int c = 0; c < 2000; c++) g[r][c] = (r + c) % 2 == 0 ? '1' : '0';
            assertEquals(2_000_000, Perf.within(3000, "O(R×C)", () -> countAndCheckUnchanged(g)));
        }
    }
}
