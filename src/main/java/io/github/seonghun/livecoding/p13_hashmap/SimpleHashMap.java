package io.github.seonghun.livecoding.p13_hashmap;

/**
 * [문제 13] 해시맵 직접 구현                          난이도 ★★★★☆ · 권장 30분
 *
 * <p>{@code java.util.Map} 구현체를 쓰지 않고 해시맵을 구현하라.
 * 구현 클래스는 인자 없는 생성자 {@code public SimpleHashMapSolution()} 을 가진다.
 *
 * <h3>동작</h3>
 * <ul>
 *   <li>{@link #put}: 이전 값을 반환 (없었으면 null).</li>
 *   <li>{@link #get}: 값 반환, 없으면 null.</li>
 *   <li>{@link #remove}: 제거된 값 반환, 없었으면 null.</li>
 *   <li>키 비교는 {@code ==} 가 아니라 {@code hashCode()} + {@code equals()}.</li>
 *   <li><b>null 키</b>는 {@link NullPointerException}. null 값은 들어오지 않는다고 가정.</li>
 * </ul>
 *
 * <h3>제약 / 생각해볼 것</h3>
 * <ul>
 *   <li>필드에 {@code java.util.Map} 타입 사용 금지 (테스트가 리플렉션으로 검사함). 배열은 자유.</li>
 *   <li>원소가 많아지면 버킷 배열을 늘려야(resize) 평균 O(1) 이 유지된다.</li>
 *   <li>{@code hashCode()} 는 음수일 수 있고, {@code Integer.MIN_VALUE} 일 수도 있다.</li>
 *   <li>모든 키의 hashCode 가 같아도 정답은 맞아야 한다 (느려지는 건 괜찮음).</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> put / get / remove 평균 O(1)
 */
public interface SimpleHashMap<K, V> {

    V put(K key, V value);

    V get(K key);

    V remove(K key);

    boolean containsKey(K key);

    int size();

    default boolean isEmpty() {
        return size() == 0;
    }
}
