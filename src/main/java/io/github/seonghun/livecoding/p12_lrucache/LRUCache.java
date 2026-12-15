package io.github.seonghun.livecoding.p12_lrucache;

/**
 * [문제 12] LRU 캐시                                 난이도 ★★★★☆ · 권장 30분
 *
 * <p>용량이 고정된 LRU(Least Recently Used) 캐시를 구현하라.
 * 구현 클래스는 {@code public LRUCacheSolution(int capacity)} 생성자를 가진다.
 *
 * <h3>동작</h3>
 * <ul>
 *   <li>{@link #get}: 키가 있으면 값을 반환하고 그 키를 "가장 최근 사용" 으로 갱신. 없으면 {@code null}.</li>
 *   <li>{@link #put}: 키가 있으면 값 갱신 + 최근 사용으로 갱신. 없으면 삽입하되,
 *       용량이 가득 찼다면 <b>가장 오래 전에 사용된</b> 키를 먼저 제거.</li>
 *   <li>{@code capacity <= 0} 이면 생성자에서 {@link IllegalArgumentException}.</li>
 *   <li>key, value 는 null 이 들어오지 않는다고 가정.</li>
 * </ul>
 *
 * <h3>제약</h3>
 * <ul>
 *   <li><b>{@link java.util.LinkedHashMap} 사용 금지</b> (상속 포함). HashMap 은 사용 가능.</li>
 *   <li>get / put 모두 <b>O(1)</b>.</li>
 * </ul>
 *
 * <h3>예시</h3>
 * <pre>
 * cache = new LRUCacheSolution&lt;&gt;(2)
 * put(1, "a"); put(2, "b");
 * get(1)      -> "a"     // 이제 1 이 최근, 2 가 가장 오래됨
 * put(3, "c")            // 2 제거
 * get(2)      -> null
 * </pre>
 */
public interface LRUCache<K, V> {

    V get(K key);

    void put(K key, V value);

    int size();

    int capacity();
}
