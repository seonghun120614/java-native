package io.github.seonghun.livecoding.p08_median;

/**
 * [문제 08] 스트림의 중앙값                           난이도 ★★★☆☆ · 권장 20분
 *
 * <p>정수가 하나씩 들어오는 스트림에서, 지금까지 들어온 수들의 중앙값을 언제든 조회할 수 있게 하라.
 *
 * <ul>
 *   <li>원소 개수가 홀수: 정렬했을 때 가운데 값.</li>
 *   <li>원소 개수가 짝수: 가운데 두 값의 평균 (double).</li>
 * </ul>
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>값은 int 전체 범위. (두 값 평균 계산 시 오버플로우 주의)</li>
 *   <li>원소가 없을 때 {@link #findMedian()} 은 {@link java.util.NoSuchElementException}.</li>
 *   <li>addNum / findMedian 이 최대 1,000,000 번씩 번갈아 호출될 수 있다.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> addNum O(log n), findMedian O(1)
 *
 * <h3>예시</h3>
 * <pre>
 * addNum(1); addNum(2); findMedian() -> 1.5
 * addNum(3);            findMedian() -> 2.0
 * </pre>
 */
public interface MedianFinder {

    void addNum(int num);

    double findMedian();
}
