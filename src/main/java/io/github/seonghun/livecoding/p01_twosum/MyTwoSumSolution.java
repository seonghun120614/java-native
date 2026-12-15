package io.github.seonghun.livecoding.p01_twosum;

import java.util.HashMap;
import java.util.Map;

/**
 * @author seonghun120614@github.com
 * @since 26. 12. 14. */
public class MyTwoSumSolution implements TwoSum {
    private final static int[] NOT_FOUND = {};

    @Override
    public int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();

        for (int i = 0 ; i < nums.length ; i++) {
            long diff = (long)target - nums[i];

            if (Integer.MIN_VALUE <= diff && diff <= Integer.MAX_VALUE) {
                Integer key = (int) diff;

                if (seen.containsKey(key)) {
                    int j = seen.get(key);
                    return new int[] { Math.min(i, j), Math.max(i, j) };
                }

                seen.putIfAbsent(nums[i], i);
            }
        }

        return NOT_FOUND;
    }
}
