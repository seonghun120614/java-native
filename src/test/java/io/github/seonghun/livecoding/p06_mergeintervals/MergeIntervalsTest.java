package io.github.seonghun.livecoding.p06_mergeintervals;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[06] 구간 병합")
class MergeIntervalsTest {

    private final MergeIntervals sut = new MergeIntervalsSolution();

    private static String str(int[][] a) {
        return Arrays.deepToString(a);
    }

    private void check(int[][] input, int[][] expected) {
        String in = str(input);
        int[][] actual = sut.merge(input);
        assertEquals(str(expected), str(actual), "input=" + in);
    }

    /** 좌표를 2배로 늘려 칠하는 방식의 브루트포스 (작은 좌표 전용). */
    private static int[][] brute(int[][] intervals) {
        boolean[] covered = new boolean[2 * 40 + 1];
        for (int[] iv : intervals) for (int x = 2 * iv[0]; x <= 2 * iv[1]; x++) covered[x] = true;
        List<int[]> out = new ArrayList<>();
        for (int x = 0; x < covered.length; x++) {
            if (!covered[x]) continue;
            int s = x;
            while (x + 1 < covered.length && covered[x + 1]) x++;
            out.add(new int[]{s / 2, x / 2});
        }
        return out.toArray(new int[0][]);
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            check(new int[][]{{1, 3}, {8, 10}, {2, 6}, {15, 18}}, new int[][]{{1, 6}, {8, 10}, {15, 18}});
        }

        @Test
        void touching() {
            check(new int[][]{{1, 4}, {4, 5}}, new int[][]{{1, 5}});
        }

        @Test
        void containing() {
            check(new int[][]{{1, 10}, {2, 3}, {4, 5}}, new int[][]{{1, 10}});
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 입력 / 하나")
        void emptyAndSingle() {
            check(new int[][]{}, new int[][]{});
            check(new int[][]{{5, 5}}, new int[][]{{5, 5}});
        }

        @Test
        @DisplayName("[1,2],[3,4] 는 겹치지 않음")
        void adjacentIntegersDoNotMerge() {
            check(new int[][]{{3, 4}, {1, 2}}, new int[][]{{1, 2}, {3, 4}});
        }

        @Test
        @DisplayName("역순 정렬된 입력")
        void reverseOrder() {
            check(new int[][]{{9, 10}, {5, 8}, {1, 5}}, new int[][]{{1, 8}, {9, 10}});
        }

        @Test
        @DisplayName("앞 구간이 뒤 구간을 완전히 포함 — end 를 max 로 갱신해야 함")
        void endMustBeMax() {
            check(new int[][]{{1, 10}, {2, 3}, {11, 12}}, new int[][]{{1, 10}, {11, 12}});
        }

        @Test
        @DisplayName("동일 구간 중복, 점 구간")
        void duplicatesAndPoints() {
            check(new int[][]{{2, 2}, {1, 3}, {1, 3}, {7, 7}, {7, 7}}, new int[][]{{1, 3}, {7, 7}});
        }

        @Test
        @DisplayName("int 경계값 (a[0] - b[0] 비교자는 오버플로우)")
        void extremes() {
            check(new int[][]{{Integer.MAX_VALUE, Integer.MAX_VALUE}, {Integer.MIN_VALUE, 0}, {1, 2}},
                    new int[][]{{Integer.MIN_VALUE, 0}, {1, 2}, {Integer.MAX_VALUE, Integer.MAX_VALUE}});
            check(new int[][]{{Integer.MIN_VALUE, Integer.MAX_VALUE}, {0, 0}},
                    new int[][]{{Integer.MIN_VALUE, Integer.MAX_VALUE}});
        }

        @Test
        @DisplayName("랜덤 — 브루트포스와 비교")
        void randomAgainstBruteForce() {
            Random r = new Random(6);
            for (int t = 0; t < 3000; t++) {
                int n = r.nextInt(8);
                int[][] in = new int[n][];
                for (int i = 0; i < n; i++) {
                    int a = r.nextInt(41), b = r.nextInt(41);
                    in[i] = new int[]{Math.min(a, b), Math.max(a, b)};
                }
                int[][] expected = brute(in);
                check(in, expected);
            }
        }
    }

    @Nested
    @DisplayName("성능 (구간 500,000개)")
    class Performance {
        @Test
        @DisplayName("서로 겹치지 않는 구간들 (셔플) — O(n^2) 이면 시간 초과")
        void disjoint() {
            int n = 500_000;
            int[][] in = new int[n][];
            for (int i = 0; i < n; i++) in[i] = new int[]{i * 3, i * 3 + 1};
            Random r = new Random(66);
            for (int i = n - 1; i > 0; i--) {
                int j = r.nextInt(i + 1);
                int[] tmp = in[i]; in[i] = in[j]; in[j] = tmp;
            }
            int[][] out = Perf.within(2000, "O(n log n)", () -> sut.merge(in));
            assertEquals(n, out.length);
            for (int i = 0; i < n; i++) assertArrayEquals(new int[]{i * 3, i * 3 + 1}, out[i]);
        }

        @Test
        @DisplayName("전부 하나로 합쳐지는 구간들")
        void allMerge() {
            int n = 500_000;
            Random r = new Random(67);
            int[][] in = new int[n][];
            for (int i = 0; i < n; i++) {
                int s = r.nextInt(1_000_000);
                in[i] = new int[]{s, s + 10};
            }
            in[0] = new int[]{-5, 2_000_000};
            int[][] out = Perf.within(2000, "O(n log n)", () -> sut.merge(in));
            assertEquals(str(new int[][]{{-5, 2_000_000}}), str(out));
        }
    }
}
