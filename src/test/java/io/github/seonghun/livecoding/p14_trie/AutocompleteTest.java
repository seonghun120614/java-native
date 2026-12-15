package io.github.seonghun.livecoding.p14_trie;

import io.github.seonghun.livecoding.support.Perf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableSet;
import java.util.Random;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("[14] 자동완성 (Trie)")
class AutocompleteTest {

    private final Autocomplete sut = new AutocompleteSolution();

    private static NavigableSet<String> withPrefix(TreeSet<String> set, String prefix) {
        // 'a'..'z' 만 쓰므로 prefix + '{' 가 상한
        return set.subSet(prefix, true, prefix + '{', false);
    }

    private static List<String> modelAutocomplete(TreeSet<String> set, String prefix, int limit) {
        List<String> out = new ArrayList<>();
        for (String s : withPrefix(set, prefix)) {
            if (out.size() >= limit) break;
            out.add(s);
        }
        return out;
    }

    private static String randomWord(Random r, int minLen, int maxLen, int alphabet) {
        int len = r.nextInt(minLen, maxLen + 1);
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) sb.append((char) ('a' + r.nextInt(alphabet)));
        return sb.toString();
    }

    @Nested
    @DisplayName("기본")
    class Basic {
        @Test
        void example() {
            for (String w : List.of("app", "apple", "apply", "bat")) sut.insert(w);
            assertTrue(sut.contains("app"));
            assertFalse(sut.contains("ap"), "접두사일 뿐 단어가 아님");
            assertFalse(sut.contains("apples"));
            assertEquals(3, sut.countWithPrefix("app"));
            assertEquals(4, sut.countWithPrefix(""));
            assertEquals(List.of("app", "apple"), sut.autocomplete("app", 2));
            assertEquals(List.of("app", "apple", "apply"), sut.autocomplete("ap", 10));
        }

        @Test
        @DisplayName("사전순 정렬 (삽입 순서와 무관)")
        void lexicographic() {
            for (String w : List.of("cb", "ca", "c", "cab", "caa", "d")) sut.insert(w);
            assertEquals(List.of("c", "ca", "caa", "cab", "cb"), sut.autocomplete("c", 10));
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    class Edge {
        @Test
        @DisplayName("빈 트라이")
        void emptyTrie() {
            assertFalse(sut.contains("a"));
            assertFalse(sut.contains(""));
            assertEquals(0, sut.countWithPrefix(""));
            assertEquals(List.of(), sut.autocomplete("", 5));
        }

        @Test
        @DisplayName("중복 삽입은 한 번으로")
        void duplicateInsert() {
            sut.insert("go");
            sut.insert("go");
            sut.insert("go");
            assertEquals(1, sut.countWithPrefix("g"));
            assertEquals(List.of("go"), sut.autocomplete("g", 10));
        }

        @Test
        @DisplayName("빈 문자열 단어")
        void emptyWord() {
            sut.insert("");
            assertTrue(sut.contains(""));
            assertFalse(sut.contains("a"));
            sut.insert("a");
            assertEquals(2, sut.countWithPrefix(""));
            assertEquals(List.of("", "a"), sut.autocomplete("", 10));
        }

        @Test
        @DisplayName("없는 접두사 / prefix 가 단어보다 긺")
        void missingPrefix() {
            sut.insert("abc");
            assertEquals(0, sut.countWithPrefix("abd"));
            assertEquals(0, sut.countWithPrefix("abcd"));
            assertEquals(List.of(), sut.autocomplete("abcd", 3));
            assertEquals(List.of(), sut.autocomplete("z", 3));
        }

        @Test
        @DisplayName("limit = 0 / limit 이 결과보다 큼")
        void limits() {
            sut.insert("a");
            sut.insert("ab");
            assertEquals(List.of(), sut.autocomplete("a", 0));
            assertEquals(List.of("a", "ab"), sut.autocomplete("a", 100));
        }

        @Test
        @DisplayName("반환 리스트를 수정해도 내부 상태에 영향 없음")
        void defensiveResult() {
            sut.insert("x");
            List<String> res = sut.autocomplete("x", 5);
            try {
                res.clear();
            } catch (UnsupportedOperationException ignored) {
                // 불변 리스트도 OK
            }
            assertEquals(List.of("x"), sut.autocomplete("x", 5));
        }

        @Test
        @DisplayName("랜덤 — TreeSet 모델과 비교")
        void randomAgainstModel() {
            Random r = new Random(14);
            TreeSet<String> model = new TreeSet<>();
            for (int t = 0; t < 20_000; t++) {
                String w = randomWord(r, 0, 5, 3);
                switch (r.nextInt(4)) {
                    case 0 -> {
                        sut.insert(w);
                        model.add(w);
                    }
                    case 1 -> assertEquals(model.contains(w), sut.contains(w), "contains " + w);
                    case 2 -> assertEquals(withPrefix(model, w).size(), sut.countWithPrefix(w), "count " + w);
                    default -> {
                        int limit = r.nextInt(6);
                        assertEquals(modelAutocomplete(model, w, limit), sut.autocomplete(w, limit),
                                "autocomplete " + w + " limit=" + limit);
                    }
                }
            }
        }
    }

    @Nested
    @DisplayName("성능 (단어 200,000개, 쿼리 200,000번)")
    class Performance {
        @Test
        @DisplayName("짧은 접두사 쿼리 — 매번 전체 단어를 훑으면 시간 초과")
        void manyQueries() {
            Random r = new Random(1414);
            String[] words = new String[200_000];
            for (int i = 0; i < words.length; i++) words[i] = randomWord(r, 3, 20, 26);
            String[] prefixes = new String[200_000];
            for (int i = 0; i < prefixes.length; i++) prefixes[i] = randomWord(r, 0, 2, 26);

            long[] countSum = new long[1];
            List<List<String>> sample = new ArrayList<>();
            Perf.within(4000, "insert/count O(L), autocomplete O(L + limit·len)", () -> {
                for (String w : words) sut.insert(w);
                for (int i = 0; i < prefixes.length; i++) {
                    countSum[0] += sut.countWithPrefix(prefixes[i]);
                    List<String> res = sut.autocomplete(prefixes[i], 10);
                    if (i % 100 == 0) sample.add(res);
                }
            });

            TreeSet<String> model = new TreeSet<>(List.of(words));
            for (int i = 0, s = 0; i < prefixes.length; i += 100, s++) {
                assertEquals(modelAutocomplete(model, prefixes[i], 10), sample.get(s), "prefix=" + prefixes[i]);
            }
            long expected = 0;
            java.util.Map<String, Integer> cache = new java.util.HashMap<>();
            for (String p : prefixes) expected += cache.computeIfAbsent(p, k -> withPrefix(model, k).size());
            assertEquals(expected, countSum[0]);
        }
    }
}
