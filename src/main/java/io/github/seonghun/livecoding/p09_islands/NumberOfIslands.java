package io.github.seonghun.livecoding.p09_islands;

/**
 * [문제 09] 섬의 개수                                 난이도 ★★★☆☆ · 권장 20분
 *
 * <p>{@code '1'}(땅) 과 {@code '0'}(물) 로 이루어진 2차원 격자가 주어진다.
 * 상하좌우로 연결된 땅의 덩어리 하나를 섬이라 할 때, 섬의 개수를 반환하라. (대각선은 연결 아님)
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>격자는 직사각형이며 최대 2000 × 2000. 행 0개 또는 열 0개일 수도 있다.</li>
 *   <li><b>입력 격자를 변경하지 말 것.</b> (호출 후 원본이 그대로여야 함)</li>
 *   <li>격자 전체가 땅일 수도 있다 → 깊은 재귀는 {@link StackOverflowError} 가 날 수 있다.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O(R × C)
 *
 * <h3>예시</h3>
 * <pre>
 * 11000
 * 11000
 * 00100   -> 3
 * 00011
 * </pre>
 */
public interface NumberOfIslands {
    int countIslands(char[][] grid);
}
