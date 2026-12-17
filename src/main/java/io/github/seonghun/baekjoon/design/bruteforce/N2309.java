package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

/**
 * 일곱 난쟁이</br>
 * https://acmicpc.net/problem/2309</br>
 * ./gradlew test --tests '*N2309Test'
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N2309 {
    private static final BufferedReader BR =
            new BufferedReader(new InputStreamReader(System.in));
    private static final StringBuilder SB = new StringBuilder();

    // 9 * 8 * 7 / (3 * 2 * 1) = 84, 84 ^ 3 < 10^6 < 2 * 10^8
    // O(N^3) 이하로 줄여야 함
    public static void main(String[] args) throws IOException {
        int[] arr = new int[9];
        for (int i = 0 ; i < 9 ; i++)
            arr[i] = Integer.parseInt(BR.readLine());
        Arrays.sort(arr);

        int[] liars = bruteforce(arr, 100);
        for (int i = 0 ; i < 9 ; i++) {
            if (i == liars[0] || i == liars[1]) continue;
            SB.append(arr[i]).append("\n");
        }

        System.out.println(SB);
    }

    // Bruteforce O(N^2)
    private static int[] bruteforce(int[] arr, int target) {
        int sum = Arrays.stream(arr).sum();

        for (int i = 0 ; i < arr.length - 1 ; i++) {
            for (int j = i+1 ; j < arr.length ; j++) {
                if (target == (sum - arr[i] - arr[j]))
                    return new int[] {i, j};
            }
        }

        return null;
    }
}
