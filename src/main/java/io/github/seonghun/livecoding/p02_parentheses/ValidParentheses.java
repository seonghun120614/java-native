package io.github.seonghun.livecoding.p02_parentheses;

/**
 * [문제 02] 올바른 괄호                              난이도 ★☆☆☆☆ · 권장 10분
 *
 * <p>문자열 {@code s} 가 {@code ( ) [ ] { }} 여섯 문자로만 이루어져 있을 때,
 * 올바른 괄호 문자열인지 판별하라.
 *
 * <h3>올바른 괄호 문자열</h3>
 * <ul>
 *   <li>여는 괄호는 같은 종류의 닫는 괄호로 닫혀야 한다.</li>
 *   <li>여는 괄호는 올바른 순서로 닫혀야 한다.</li>
 *   <li>빈 문자열은 올바르다.</li>
 * </ul>
 *
 * <h3>조건</h3> {@code s} 는 null 이 아니고 길이는 최대 2,000,000.
 *
 * <h3>목표 복잡도</h3> 시간 O(n), 공간 O(n)
 *
 * <h3>예시</h3>
 * <pre>
 * "()[]{}"  -> true
 * "{[]}"    -> true
 * "([)]"    -> false
 * "(("      -> false
 * "))"      -> false
 * </pre>
 */
public interface ValidParentheses {
    boolean isValid(String s);
}
