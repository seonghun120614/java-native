package io.github.seonghun.livecoding.p05_longestsubstring;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[05] 중복 없는 가장 긴 부분 문자열")
class LongestUniqueSubstringTest {

    private final LongestUniqueSubstring sut = new LongestUniqueSubstringSolution();

    private static int brute(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            Set<Character> seen = new HashSet<>();
            for (int j = i; j < s.length() && seen.add(s.charAt(j)); j++) best = Math.max(best, j - i + 1);
        }
        return best;
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @ParameterizedTest(name = "\"{0}\" -> {1}")
        @CsvSource({"abcabcbb, 3", "bbbbb, 1", "pwwkew, 3", "abcdef, 6"})
        void examples(String s, int expected) {
            assertEquals(expected, sut.lengthOfLongestSubstring(s));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 문자열 / 한 글자 / 공백")
        void tiny() {
            assertEquals(0, sut.lengthOfLongestSubstring(""));
            assertEquals(1, sut.lengthOfLongestSubstring("a"));
            assertEquals(1, sut.lengthOfLongestSubstring(" "));
            assertEquals(1, sut.lengthOfLongestSubstring("  "));
        }

        @Test
        @DisplayName("\"abba\" — 왼쪽 포인터가 뒤로 가면 안 됨")
        void leftPointerMustNotMoveBack() {
            assertEquals(2, sut.lengthOfLongestSubstring("abba"));
        }

        @Test
        @DisplayName("\"dvdf\" — 중복 발견 시 처음부터 다시 시작하면 틀림")
        void dvdf() {
            assertEquals(3, sut.lengthOfLongestSubstring("dvdf"));
        }

        @Test
        @DisplayName("답이 문자열 끝에 위치")
        void answerAtEnd() {
            assertEquals(5, sut.lengthOfLongestSubstring("aaaabcde"));
        }

        @Test
        @DisplayName("ASCII 가 아닌 문자 (한글, 이모지 surrogate)")
        void nonAscii() {
            assertEquals(3, sut.lengthOfLongestSubstring("가나다가나"));
            assertEquals(3, sut.lengthOfLongestSubstring("한글 한글"), "\"한글 \", \"글 한\" 등 길이 3");
            assertEquals(2, sut.lengthOfLongestSubstring("😀😀"), "char 단위로 센다");
        }

        @Test
        @DisplayName("랜덤 — 브루트포스와 비교")
        void randomAgainstBruteForce() {
            Random r = new Random(5);
            for (int t = 0; t < 2000; t++) {
                int len = r.nextInt(30);
                int alphabet = 1 + r.nextInt(8);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < len; i++) sb.append((char) ('a' + r.nextInt(alphabet)));
                String s = sb.toString();
                assertEquals(brute(s), sut.lengthOfLongestSubstring(s), s);
            }
        }
    }

    @Nested
    @DisplayName("성능 (길이 1,000,000)")
    class Performance {
        @Test
        @DisplayName("서로 다른 문자 20,000종 반복 — O(n·k) 이면 시간 초과")
        void manyDistinctChars() {
            int k = 20_000;
            StringBuilder sb = new StringBuilder(1_000_000);
            for (int i = 0; i < 1_000_000; i++) sb.append((char) (0x4E00 + (i % k)));
            String s = sb.toString();
            assertEquals(k, Perf.within(1500, "O(n)", () -> sut.lengthOfLongestSubstring(s)));
        }

        @Test
        @DisplayName("소문자 랜덤")
        void randomLowercase() {
            Random r = new Random(55);
            StringBuilder sb = new StringBuilder(1_000_000);
            for (int i = 0; i < 1_000_000; i++) sb.append((char) ('a' + r.nextInt(26)));
            String s = sb.toString();
            int res = Perf.within(1500, "O(n)", () -> sut.lengthOfLongestSubstring(s));
            assertTrue(res >= 1 && res <= 26);
        }
    }
}
