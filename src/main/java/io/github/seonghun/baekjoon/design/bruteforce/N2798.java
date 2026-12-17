package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

/**
 * 블랙잭</br>
 * https://acmicpc.net/problem/2798</br>
 * 3 <= N <= 100, 10 <= M <= 300,000</br>
 * ./gradlew test --tests '*N2798Test'
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N2798 {
    private static final BufferedReader br =
            new BufferedReader(new InputStreamReader(System.in));

    public static void main(String[] args) throws IOException {
        int m = Arrays.stream(br.readLine().split(" "))
                      .skip(1)
                      .mapToInt(Integer::parseInt)
                      .findFirst()
                      .orElseThrow(IllegalArgumentException::new);
        int[] arr = Arrays.stream(br.readLine().split(" "))
                          .mapToInt(Integer::parseInt)
                          .toArray();
        System.out.println(bruteforce(m, arr));
    }

    // 10^(2 * 3) <= 1 x 10^8 이므로 사용 가능
    // 삼중 반복
    private static int bruteforce(int m, int[] cards) {
        int res = 0;

        for (int i = 0; i < cards.length - 2; i++) {
            for (int j = i + 1; j < cards.length - 1; j++) {
                for (int k = j + 1; k < cards.length; k++) {
                    // 300,000 * 3 < 21억
                    int sum = cards[i] + cards[j] + cards[k];
                    if (sum <= m)
                        res = Math.max(res, sum);
                }
            }
        }

        return res;
    }
}
