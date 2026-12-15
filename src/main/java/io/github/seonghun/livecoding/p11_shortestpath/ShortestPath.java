package io.github.seonghun.livecoding.p11_shortestpath;

/**
 * [문제 11] 단일 출발점 최단 거리 (Dijkstra)            난이도 ★★★☆☆ · 권장 25분
 *
 * <p>정점 {@code 0 ~ n-1} 과 <b>방향</b> 간선 {@code edges[i] = {u, v, w}} (u → v, 가중치 w) 가 주어진다.
 * {@code source} 에서 모든 정점까지의 최단 거리를 반환하라. 도달 불가능한 정점은 {@code -1}.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li>{@code 1 <= n <= 200,000}, 간선 최대 1,000,000.</li>
 *   <li>{@code 0 <= w <= 1,000,000,000}. 경로 길이는 int 범위를 넘을 수 있다 → 반환형이 long.</li>
 *   <li>자기 루프, 같은 두 정점 사이 여러 간선(평행 간선) 이 있을 수 있다.</li>
 * </ul>
 *
 * <h3>목표 복잡도</h3> 시간 O((V + E) log V)
 *
 * <h3>예시</h3>
 * <pre>
 * n = 4, edges = [[0,1,4],[0,2,1],[2,1,2],[1,3,1]], source = 0
 *   -> [0, 3, 1, 4]
 * </pre>
 */
public interface ShortestPath {
    long[] shortestDistances(int n, int[][] edges, int source);
}
