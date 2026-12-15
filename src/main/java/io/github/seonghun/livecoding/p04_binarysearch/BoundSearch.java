package io.github.seonghun.livecoding.p04_binarysearch;

/**
 * [문제 04] Lower Bound / Upper Bound                난이도 ★★☆☆☆ · 권장 15분
 *
 * <p>오름차순(비내림차순) 정렬된 int 배열 {@code a} 와 {@code target} 이 주어진다.
 *
 * <ul>
 *   <li>{@link #lowerBound}: {@code a[i] >= target} 인 <b>가장 작은</b> 인덱스 i. 없으면 {@code a.length}.</li>
 *   <li>{@link #upperBound}: {@code a[i] >  target} 인 <b>가장 작은</b> 인덱스 i. 없으면 {@code a.length}.</li>
 *   <li>{@link #count}: 배열에서 target 의 개수. (위 두 메서드를 활용해 보자)</li>
 * </ul>
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>{@link java.util.Arrays#binarySearch} 등 라이브러리 탐색 함수 사용 금지.</li>
 *   <li>중복 값이 있을 수 있다. 값은 int 전체 범위.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 각 호출 O(log n)
 *
 * <h3>예시</h3>
 * <pre>
 * a = [1, 2, 2, 2, 5]
 * lowerBound(a, 2) -> 1     upperBound(a, 2) -> 4     count(a, 2) -> 3
 * lowerBound(a, 3) -> 4     upperBound(a, 3) -> 4     count(a, 3) -> 0
 * lowerBound(a, 9) -> 5     lowerBound(a, 0) -> 0
 * </pre>
 */
public interface BoundSearch {

    int lowerBound(int[] a, int target);

    int upperBound(int[] a, int target);

    int count(int[] a, int target);
}
