package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;

/**
 * 스타트와 링크</br>
 * https://acmicpc.net/problem/14889</br>
 * </br>
 * <p>
 * N 짝수, 스타트 팀, 링크 팀으로 N/2</br>
 * 4 ≤ N ≤ 20</br>
 * 스털링 근사에 의해 N_C_(N/2) ~= 2^N 이고, 2^20 < 10^7 > 2 * 10^8</br>
 * <p>
 * 브루트포스 사용가능
 * <p>
 * ./gradlew test --tests '*N14889Test'
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N14889 {
    private static final BufferedReader BR = new BufferedReader(new InputStreamReader(System.in));

    private static int diff = Integer.MAX_VALUE;
    private static int n;
    private static int[][] s;

    public static void main(String[] args) throws IOException {
        n = Integer.parseInt(BR.readLine());
        s = new int[n][n];

        for (int i = 0; i < n; i++) {
            s[i] = Arrays.stream(BR.readLine().split(" "))
                         .mapToInt(Integer::parseInt)
                         .toArray();
        }

        bruteforce(new ArrayList<>(), 0, n/2);
        System.out.println(diff);
    }

    public static void bruteforce(List<Integer> chosen, int from, int cnt) {
        if (cnt == 0) {
            List<Integer> end = new ArrayList<>();
            int start = 0, link = 0;

            // link 팀 추리기
            for (int i = 0; i < n ; i++)
                if (!chosen.contains(i)) end.add(i);

            // start 팀
            for (int i = 0 ; i < chosen.size()-1 ; i++)
                for (int j = i+1 ; j < chosen.size() ; j++)
                    start += s[chosen.get(i)][chosen.get(j)] + s[chosen.get(j)][chosen.get(i)];

            // link 팀
            for (int i = 0 ; i < end.size()-1 ; i++)
                for (int j = i+1 ; j < end.size() ; j++)
                    link += s[end.get(i)][end.get(j)] + s[end.get(j)][end.get(i)];

            diff = Math.min(diff, Math.abs(link - start));
            return;
        }

        for (int i = from ; i < n ; i++) {
            if (chosen.contains(i)) continue;
            chosen.add(i);
            bruteforce(chosen, i+1, cnt-1);
            chosen.remove(chosen.size() - 1);
        }
    }
}
