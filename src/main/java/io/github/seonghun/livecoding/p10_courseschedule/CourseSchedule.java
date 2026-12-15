package io.github.seonghun.livecoding.p10_courseschedule;

/**
 * [문제 10] 수강 순서 (위상 정렬)                     난이도 ★★★☆☆ · 권장 25분
 *
 * <p>{@code 0 ~ n-1} 번 과목이 있고, {@code prerequisites[i] = {a, b}} 는
 * "a 를 듣기 전에 b 를 먼저 들어야 한다" 를 뜻한다.
 * 모든 과목을 들을 수 있는 순서 하나를 반환하라. 불가능하면(사이클) 길이 0 배열을 반환한다.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>{@code 1 <= n <= 200,000}, 선수 관계 수 최대 1,000,000.</li>
 *   <li>중복된 선수 관계가 있을 수 있다. {@code {a, a}} (자기 자신) 도 들어올 수 있다 → 불가능.</li>
 *   <li>가능한 순서가 여러 개면 아무거나.</li>
 *   <li>200,000 길이의 일직선 의존 관계도 들어온다 → 깊은 재귀 주의.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O(V + E)
 *
 * <h3>예시</h3>
 * <pre>
 * n = 4, [[1,0],[2,0],[3,1],[3,2]] -> [0,1,2,3] 또는 [0,2,1,3]
 * n = 2, [[1,0],[0,1]]             -> []
 * </pre>
 */
public interface CourseSchedule {
    int[] findOrder(int n, int[][] prerequisites);
}
