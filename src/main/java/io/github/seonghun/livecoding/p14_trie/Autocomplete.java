package io.github.seonghun.livecoding.p14_trie;

import java.util.List;

/**
 * [문제 14] 자동완성 (Trie)                           난이도 ★★★★☆ · 권장 30분
 *
 * <p>단어를 저장하고 접두사로 검색하는 자료구조를 구현하라.
 * 구현 클래스는 인자 없는 생성자 {@code public AutocompleteSolution()} 을 가진다.
 *
 * <h3>동작</h3>
 * <ul>
 *   <li>{@link #insert}: 단어 추가. 같은 단어를 여러 번 넣어도 한 번으로 친다.</li>
 *   <li>{@link #contains}: 정확히 그 단어가 저장되어 있는지.</li>
 *   <li>{@link #countWithPrefix}: prefix 로 시작하는 <b>서로 다른</b> 저장 단어 수. (단어 자신도 포함)</li>
 *   <li>{@link #autocomplete}: prefix 로 시작하는 저장 단어들을 <b>사전순</b>으로 최대 limit 개.</li>
 * </ul>
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>단어/접두사는 소문자 {@code a-z} 로만 이루어짐. 빈 문자열("") 도 들어올 수 있다.</li>
 *   <li>단어 수 최대 200,000, 각 길이 최대 20. 쿼리 최대 200,000 번.</li>
 *   <li>{@code limit >= 0}.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3>
 * <ul>
 *   <li>insert / contains / countWithPrefix: O(L)  (L = 문자열 길이)</li>
 *   <li>autocomplete: O(L + limit × 최대 단어 길이) 정도. 저장된 전체 단어 수에 비례하면 안 됨.</li>
 * </ul>
 *
 * <h3>예시</h3>
 * <pre>
 * insert("app"); insert("apple"); insert("apply"); insert("bat");
 * contains("ap")            -> false
 * countWithPrefix("app")    -> 3
 * autocomplete("app", 2)    -> ["app", "apple"]
 * </pre>
 */
public interface Autocomplete {

    void insert(String word);

    boolean contains(String word);

    int countWithPrefix(String prefix);

    List<String> autocomplete(String prefix, int limit);
}
