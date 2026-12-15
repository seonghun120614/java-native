package io.github.seonghun.livecoding.p06_mergeintervals;

/**
 * [문제 06] 구간 병합                                난이도 ★★☆☆☆ · 권장 15분
 *
 * <p>닫힌 구간 {@code [start, end]} 들의 배열이 주어진다. 겹치는 구간을 모두 병합하여
 * <b>start 오름차순</b>으로 반환하라.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>각 구간은 길이 2 배열이며 {@code start <= end}. 값은 int 전체 범위.</li>
 *   <li>입력은 정렬되어 있지 않다. 구간 수는 0 이상 500,000 이하.</li>
 *   <li>끝점이 맞닿은 경우({@code [1,2]}, {@code [2,3]})도 겹치는 것으로 본다 → {@code [1,3]}.</li>
 *   <li>{@code [1,2]}, {@code [3,4]} 는 겹치지 않는다 (정수가 아닌 실수 구간으로 생각).</li>
 *   <li>입력 배열의 순서를 바꾸는 것(정렬)은 허용.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O(n log n)
 *
 * <h3>예시</h3>
 * <pre>
 * [[1,3],[8,10],[2,6],[15,18]] -> [[1,6],[8,10],[15,18]]
 * [[1,4],[4,5]]                -> [[1,5]]
 * [[1,10],[2,3]]               -> [[1,10]]
 * </pre>
 */
public interface MergeIntervals {
    int[][] merge(int[][] intervals);
}
