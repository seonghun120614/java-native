package io.github.seonghun.livecoding.p07_coinchange;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[07] 동전 교환")
class CoinChangeTest {

    private final CoinChange sut = new CoinChangeSolution();

    /** 완전 탐색 + 메모 (작은 입력 전용, 해답과 다른 방식인 top-down). */
    private static int brute(int[] coins, int amount) {
        Integer[] memo = new Integer[amount + 1];
        return brute(coins, amount, memo);
    }

    private static int brute(int[] coins, int amount, Integer[] memo) {
        if (amount == 0) return 0;
        if (memo[amount] != null) return memo[amount];
        int best = Integer.MAX_VALUE;
        for (int c : coins) {
            if (c <= amount) {
                int sub = brute(coins, amount - c, memo);
                if (sub >= 0) best = Math.min(best, sub + 1);
            }
        }
        return memo[amount] = (best == Integer.MAX_VALUE ? -1 : best);
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void examples() {
            assertEquals(3, sut.minCoins(new int[]{1, 2, 5}, 11));
            assertEquals(-1, sut.minCoins(new int[]{2}, 3));
            assertEquals(1, sut.minCoins(new int[]{1, 2, 5}, 5));
        }

        @Test
        @DisplayName("그리디가 틀리는 경우")
        void greedyFails() {
            assertEquals(2, sut.minCoins(new int[]{1, 3, 4}, 6));
            assertEquals(2, sut.minCoins(new int[]{25, 10, 1, 21}, 42));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("amount = 0 이면 0")
        void zeroAmount() {
            assertEquals(0, sut.minCoins(new int[]{1}, 0));
            assertEquals(0, sut.minCoins(new int[]{7}, 0));
        }

        @Test
        @DisplayName("모든 동전이 amount 보다 큼")
        void coinsTooBig() {
            assertEquals(-1, sut.minCoins(new int[]{5, 10}, 3));
        }

        @Test
        @DisplayName("Integer.MAX_VALUE 동전 — i + coin 오버플로우 주의")
        void hugeCoin() {
            assertEquals(5, sut.minCoins(new int[]{Integer.MAX_VALUE, 1}, 5));
            assertEquals(-1, sut.minCoins(new int[]{Integer.MAX_VALUE}, 1000));
        }

        @Test
        @DisplayName("중복 동전 값")
        void duplicateCoins() {
            assertEquals(2, sut.minCoins(new int[]{3, 3, 3}, 6));
        }

        @Test
        @DisplayName("일부 금액만 만들 수 없음 (중간 값의 '불가능' 처리)")
        void unreachableMiddle() {
            assertEquals(-1, sut.minCoins(new int[]{4, 6}, 7));
            assertEquals(3, sut.minCoins(new int[]{4, 6}, 14));
        }

        @Test
        @DisplayName("입력 coins 를 변경해도 되지만 결과는 같아야 함 — 랜덤 브루트포스 비교")
        void randomAgainstBruteForce() {
            Random r = new Random(7);
            for (int t = 0; t < 500; t++) {
                int[] coins = r.ints(1 + r.nextInt(4), 1, 12).toArray();
                int amount = r.nextInt(25);
                int expected = brute(coins.clone(), amount);
                assertEquals(expected, sut.minCoins(coins, amount), Arrays.toString(coins) + " amount=" + amount);
            }
        }
    }

    @Nested
    @DisplayName("성능")
    class Performance {
        @Test
        @DisplayName("동전 100종, amount 1,000,000 — 메모 없는 재귀면 시간 초과")
        void large() {
            int[] coins = new int[100];
            for (int i = 0; i < 100; i++) coins[i] = 7 + i * 13; // 7, 20, 33, ...
            int res = Perf.within(2000, "O(coins × amount)", () -> sut.minCoins(coins, 1_000_000));
            assertTrue(res > 0, "1,000,000 은 만들 수 있어야 함");
        }

        @Test
        @DisplayName("만들 수 없는 큰 금액")
        void largeImpossible() {
            int[] coins = new int[100];
            for (int i = 0; i < 100; i++) coins[i] = 2 * (i + 1); // 전부 짝수
            assertEquals(-1, Perf.within(2000, "O(coins × amount)", () -> sut.minCoins(coins, 999_999)));
        }
    }
}
