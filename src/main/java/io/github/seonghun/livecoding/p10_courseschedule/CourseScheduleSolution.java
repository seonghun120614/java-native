package io.github.seonghun.livecoding.p10_courseschedule;

import java.util.Arrays;

public class CourseScheduleSolution implements CourseSchedule {

    @Override
    public int[] findOrder(int n, int[][] prerequisites) {
        int m = prerequisites.length;

        // 인접 리스트를 배열로 구현 (간선 100만 개라 List<List<Integer>>보다 가볍다)
        int[] head = new int[n];            // head[b] = b에서 나가는 첫 간선 번호
        Arrays.fill(head, -1);
        int[] next = new int[m];            // 같은 출발점의 다음 간선
        int[] to = new int[m];              // 간선의 도착점
        int[] indeg = new int[n];

        for (int e = 0; e < m; e++) {
            int a = prerequisites[e][0], b = prerequisites[e][1];
            to[e] = a;
            next[e] = head[b];
            head[b] = e;
            indeg[a]++;
        }

        int[] queue = new int[n];           // 큐이자 결과 배열
        int qh = 0, qt = 0;
        for (int i = 0; i < n; i++)
            if (indeg[i] == 0) queue[qt++] = i;

        while (qh < qt) {
            int cur = queue[qh++];
            for (int e = head[cur]; e != -1; e = next[e]) {
                if (--indeg[to[e]] == 0) queue[qt++] = to[e];
            }
        }

        return qt == n ? queue : new int[0];
    }
}