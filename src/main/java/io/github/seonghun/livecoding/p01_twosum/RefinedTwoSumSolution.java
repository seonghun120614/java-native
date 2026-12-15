package io.github.seonghun.livecoding.p01_twosum;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 한 번의 순회 + 해시 조회로 푸는 Two Sum.
 *
 * <p>불변식: j 번째 원소를 볼 때 {@code seen} 에는 {@code nums[0..j-1]} 의 "값 → 최초 인덱스" 가 들어 있다.
 * 따라서 짝을 찾으면 항상 {@code i < j} 이고, 같은 원소를 두 번 쓰는 일이 없다.
 *
 * <ul>
 *   <li>시간 O(n), 공간 O(n)</li>
 *   <li>보수(complement)를 long 으로 계산해 int 오버플로우로 생기는 '가짜 합' 을 배제</li>
 *   <li>입력 배열을 변경하지 않음</li>
 * </ul>
 */
public final class RefinedTwoSumSolution implements TwoSum {

    private static final int[] NOT_FOUND = {};

    @Override
    public int[] twoSum(int[] nums, int target) {
        Objects.requireNonNull(nums, "nums");

        Map<Integer, Integer> seen = new HashMap<>(nums.length);

        for (int j = 0; j < nums.length; j++) {
            long complement = (long) target - nums[j];

            if (fitsInInt(complement)) {
                Integer i = seen.get((int) complement);
                if (i != null) {
                    return new int[]{i, j};
                }
            }
            seen.putIfAbsent(nums[j], j);
        }
        return NOT_FOUND.clone();
    }

    private static boolean fitsInInt(long value) {
        return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE;
    }
}
