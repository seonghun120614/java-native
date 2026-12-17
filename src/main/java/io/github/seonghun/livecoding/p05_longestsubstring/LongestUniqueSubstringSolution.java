package io.github.seonghun.livecoding.p05_longestsubstring;

import java.util.HashMap;
import java.util.Map;

public class LongestUniqueSubstringSolution implements LongestUniqueSubstring {

    @Override
    public int lengthOfLongestSubstring(String s) {
        Map<Character, Integer> cMap = new HashMap<>();
        int left = 0, best = 0;

        for (int i = 0 ; i < s.length() ; i++) {
            char c = s.charAt(i);
            left = Math.max(left, cMap.getOrDefault(c, -1) + 1);
            cMap.put(c, i);
            best = Math.max(best, i - left + 1);
        }

        return best;
    }
}
