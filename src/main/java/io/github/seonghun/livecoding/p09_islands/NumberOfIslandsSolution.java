package io.github.seonghun.livecoding.p09_islands;

import java.util.ArrayDeque;
import java.util.Deque;

public class NumberOfIslandsSolution implements NumberOfIslands {

    @Override
    public int countIslands(char[][] grid) {
        if (grid.length == 0 || grid[0].length == 0) return 0;

        int m = grid.length, n = grid[0].length;
        final int[][] DIRS = {{1,0}, {0,1}, {-1,0}, {0,-1}};
        boolean[][] visited = new boolean[m][n];
        Deque<int[]> stack = new ArrayDeque<>();
        int cnt = 0;

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] != '1' || visited[i][j]) continue;   // 건너뛰기

                cnt++;
                visited[i][j] = true;
                stack.push(new int[]{i, j});

                while (!stack.isEmpty()) {
                    int[] cur = stack.pop();
                    for (int[] d : DIRS) {
                        int r = cur[0] + d[0], c = cur[1] + d[1];
                        if (r < 0 || c < 0 || r >= m || c >= n) continue;       // 범위
                        if (grid[r][c] != '1' || visited[r][c]) continue;       // 물 또는 방문함
                        visited[r][c] = true;                                   // 넣을 때 방문 표시
                        stack.push(new int[]{r, c});
                    }
                }
            }
        }
        return cnt;
    }
}
