package io.github.seonghun.livecoding.p07_coinchange;

/**
 * [문제 07] 동전 교환 (최소 개수)                     난이도 ★★★☆☆ · 권장 20분
 *
 * <p>동전 종류 {@code coins} 와 금액 {@code amount} 가 주어진다. 각 동전은 무한히 사용할 수 있을 때
 * {@code amount} 를 만드는 데 필요한 <b>최소 동전 개수</b>를 반환하라. 만들 수 없으면 {@code -1}.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>{@code 1 <= coins.length <= 100}, {@code 1 <= coins[i] <= Integer.MAX_VALUE}, 중복 값이 있을 수 있음.</li>
 *   <li>{@code 0 <= amount <= 1,000,000}. amount 가 0 이면 0.</li>
 *   <li>그리디(큰 동전부터)는 정답이 아니다.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O(coins × amount), 공간 O(amount)
 *
 * <h3>예시</h3>
 * <pre>
 * coins = [1, 2, 5], amount = 11 -> 3   (5 + 5 + 1)
 * coins = [2],       amount = 3  -> -1
 * coins = [1, 3, 4], amount = 6  -> 2   (3 + 3, 그리디면 4+1+1 = 3개)
 * </pre>
 */
public interface CoinChange {
    int minCoins(int[] coins, int amount);
}
