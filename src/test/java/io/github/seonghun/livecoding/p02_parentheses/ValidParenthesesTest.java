package io.github.seonghun.livecoding.p02_parentheses;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[02] 올바른 괄호")
class ValidParenthesesTest {

    private final ValidParentheses sut = new ValidParenthesesSolution();

    @Nested
    @DisplayName("기본")
    class Basic {
        @ParameterizedTest
        @ValueSource(strings = {"()", "()[]{}", "{[]}", "([]{})", "{[()()]}[]"})
        void valid(String s) {
            assertTrue(sut.isValid(s), s);
        }

        @ParameterizedTest
        @ValueSource(strings = {"(]", "([)]", "{[}]", "(()", "())"})
        void invalid(String s) {
            assertFalse(sut.isValid(s), s);
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 문자열은 올바르다")
        void empty() {
            assertTrue(sut.isValid(""));
        }

        @ParameterizedTest(name = "\"{0}\" -> false")
        @ValueSource(strings = {"(", ")", "]", "{", "((", "))", ")(", "][", "}{"})
        @DisplayName("여는/닫는 괄호만 있거나 순서가 뒤집힌 경우")
        void onlyOpenOrClose(String s) {
            assertFalse(sut.isValid(s), s);
        }

        @Test
        @DisplayName("홀수 길이")
        void oddLength() {
            assertFalse(sut.isValid("(){}["));
        }

        @Test
        @DisplayName("닫는 괄호가 먼저 와서 빈 스택에서 pop")
        void closeFirst() {
            assertFalse(sut.isValid("]()"));
        }
    }

    @Nested
    @DisplayName("성능 (길이 2,000,000)")
    class Performance {
        @Test
        @DisplayName("깊게 중첩된 괄호 — replace 반복은 O(n^2)")
        void deeplyNested() {
            int half = 1_000_000;
            String s = "(".repeat(half) + ")".repeat(half);
            assertTrue(Perf.within(1500, "O(n)", () -> sut.isValid(s)));
            String broken = "(".repeat(half) + ")".repeat(half - 1) + "]";
            assertFalse(Perf.within(1500, "O(n)", () -> sut.isValid(broken)));
        }

        @Test
        @DisplayName("혼합 패턴")
        void mixed() {
            String s = "{[()]}".repeat(333_333);
            assertTrue(Perf.within(1500, "O(n)", () -> sut.isValid(s)));
        }
    }
}
