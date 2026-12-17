package io.github.seonghun.livecoding.p11_shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

public class ShortestPathSolution implements ShortestPath {

    @Override
    public long[] shortestDistances(int n, int[][] edges, int source) {
        // 최적 경로를 출력하고 싶다면 Prev 추가
        int[] prev = new int[n];
        Arrays.fill(prev, -1);

        // 인접 리스트, 변수 세팅
        List<List<int[]>> graph = new ArrayList<>();
        for (int i = 0 ; i < n ; i++) graph.add(new ArrayList<>());
        for (int[] edge : edges) {
            graph.get(edge[0]).add(new int[] {edge[1], edge[2]});
        }

        // 실제 문제 풀이
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[source] = 0; // 출발지점은 0으로 시작지점에서는 cost/weight 가 없음

        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[1], b[1]));
        pq.offer(new long[] {source, 0}); // node, weight

        while (!pq.isEmpty()) {
            long[] cur = pq.poll();
            long d = cur[1]; // 현재 들고 가고 있는 가중치
            int u = (int) cur[0]; // 현재 위치

            if (d > dist[u]) continue; // 이미 가중치가 더 작은 path 가 존재

            // 현재 가중치가 더 나으므로 여기서 뻗어나가는 다음 가중치들 전부 다시 update
            for (int[] next : graph.get(u)) {

                int v = next[0]; // 다음 위치
                long nd = d + next[1]; // 다음 가중치

                // 다음 위치가 또다른 path 에 의해 가중치가 더 작을 수 있기 때문에
                // 그 외의 node 의 가중치만 즉, 작은 가중치만을 업데이트 후 순회하기 위해 넣음
                if (nd < dist[v]) {
                    dist[v] = nd;
                    prev[v] = u;
                    pq.offer(new long[]{v, nd});
                }
            }
        }

        // 방문 못한 애들은 못가는 것이므로 -1
        for (int i = 0; i < n; i++)
            if (dist[i] == Long.MAX_VALUE) dist[i] = -1;

        // 디버깅용: 모든 노드까지의 경로 출력
//        for (int t = 0; t < n; t++) {
//            System.out.println(t + " : " + path(prev, dist, t));
//        }
        int target = n - 1;
        System.out.println(path(prev, dist, target));

        return dist;
    }

    List<Integer> path(int[] prev, long[] dist, int target) {
        List<Integer> path = new ArrayList<>();
        if (dist[target] == -1) return path;          // 도달 불가면 빈 경로

        for (int v = target; v != -1; v = prev[v]) {  // 도착점 → 출발점 방향으로 거슬러 감
            path.add(v);
        }
        Collections.reverse(path);                    // 뒤집어서 출발점 → 도착점
        return path;
    }
}