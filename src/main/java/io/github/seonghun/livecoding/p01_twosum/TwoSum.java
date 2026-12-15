package io.github.seonghun.livecoding.p01_twosum;

/**
 * [문제 01] Two Sum                                  난이도 ★☆☆☆☆ · 권장 10분
 *
 * <p>정수 배열 {@code nums} 와 정수 {@code target} 이 주어진다.
 * {@code nums[i] + nums[j] == target} 을 만족하는 서로 다른 두 인덱스 {@code i < j} 를 찾아
 * {@code {i, j}} 로 반환하라.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>답이 여러 개라면 아무거나 하나 반환해도 된다.</li>
 *   <li>답이 없으면 길이 0 배열을 반환한다.</li>
 *   <li>{@code nums} 는 null 이 아니고, 길이는 0 이상 1,000,000 이하.</li>
 *   <li>원소와 target 은 int 전체 범위. <b>수학적으로</b> 합이 target 이어야 한다 (int 오버플로우 결과는 인정하지 않음).</li>
 *   <li>입력 배열을 변경하지 말 것.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O(n), 공간 O(n)
 *
 * <h3>예시</h3>
 * <pre>
 * nums = [2, 7, 11, 15], target = 9   ->  [0, 1]
 * nums = [3, 3],         target = 6   ->  [0, 1]
 * nums = [1, 2],         target = 10  ->  []
 * </pre>
 */
public interface TwoSum {
    int[] twoSum(int[] nums, int target);
}
