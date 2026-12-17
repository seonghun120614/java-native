package io.github.seonghun.livecoding.p02_parentheses;

import java.util.ArrayDeque;
import java.util.Deque;

public class ValidParenthesesSolution implements ValidParentheses {

    @Override
    public boolean isValid(String s) {
        char[] chars = s.toCharArray();
        Deque<Character> stack = new ArrayDeque<>();

        for (char c: chars) {
            if (c == '(') {
                stack.push(')');
            } else if (c == '{') {
                stack.push('}');
            } else if (c == '[') {
                stack.push(']');
            } else {
                Character last = stack.pollFirst();
                if (last == null || last != c) return false;
            }
        }
        return stack.isEmpty();
    }
}
