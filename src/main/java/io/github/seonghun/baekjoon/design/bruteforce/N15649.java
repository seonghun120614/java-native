package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * N과 M (1)</br>
 * https://acmicpc.net/problem/15649</br>
 * 1 ≤ M ≤ N ≤ 8 </br>
 * ./gradlew test --tests '*N15649Test'
 * <p>
 * 8^8 = 2^24 != 10,000,000 < 10^7 < 1 * 100,000,000
 * O(N^M) 사용 가능
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N15649 {
    private static final BufferedReader BR = new BufferedReader(new InputStreamReader(System.in));
    private static final StringBuffer SB = new StringBuffer();

    public static void main(String[] args) throws IOException {
        int[] nm = Arrays.stream(BR.readLine().split(" "))
                         .mapToInt(Integer::parseInt)
                         .toArray();

        bruteforce(new ArrayList<>(), nm[0], nm[1]);

        System.out.println(SB);
    }

    private static void bruteforce(
            List<Integer> chosen,
            int n, int m
    ) {
        if (m == 0) {
            for (int i : chosen)
                SB.append(i).append(" ");
            SB.append("\n");
            return;
        }
        for (int i = 1; i <= n; i++) {
            if (chosen.contains(i)) continue;

            chosen.add(i);
            bruteforce(chosen, n, m - 1);
            chosen.remove(chosen.size() - 1);
        }
    }
}
