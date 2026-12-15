package io.github.seonghun.livecoding.p05_longestsubstring;

/**
 * [문제 05] 중복 문자 없는 가장 긴 부분 문자열        난이도 ★★☆☆☆ · 권장 20분
 *
 * <p>문자열 {@code s} 에서 같은 문자가 두 번 이상 등장하지 않는 <b>연속된</b> 부분 문자열 중
 * 가장 긴 것의 길이를 반환하라.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>{@code s} 는 null 이 아니고 길이는 최대 1,000,000.</li>
 *   <li>문자는 ASCII 로 한정되지 않는다 (한글/한자 등 임의의 {@code char}). "문자" = {@code char} 하나.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O(n) (문자 종류 수 k 에 무관해야 함)
 *
 * <h3>예시</h3>
 * <pre>
 * "abcabcbb" -> 3   ("abc")
 * "bbbbb"    -> 1
 * "pwwkew"   -> 3   ("wke")
 * ""         -> 0
 * </pre>
 */
public interface LongestUniqueSubstring {
    int lengthOfLongestSubstring(String s);
}
