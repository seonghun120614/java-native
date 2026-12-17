package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

/**
 * 체스판 다시 칠하기</br>
 * https://acmicpc.net/problem/1018</br>
 * 8 <= N, M <= 50
 * ./gradlew test --tests '*N1018Test'
 * <p>
 * 50 * 50 * 8 * 8 * 2(BW) = 3200000 <= 1억
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N1018 {
    private static final BufferedReader BR =
            new BufferedReader(new InputStreamReader(System.in));

    public static void main(String[] args) throws IOException {
        int[] nm = Arrays.stream(BR.readLine().split(" "))
                         .mapToInt(Integer::parseInt)
                         .toArray();
        char[][] arr = new char[nm[0]][nm[1]];

        for (int j = 0 ; j < nm[0] ; j++) {
            char[] charArr = BR.readLine().toCharArray();
            arr[j] = charArr;
        }

        System.out.println(bruteforce(arr));
    }

    public static int bruteforce(char[][] arr) {
        final int WINDOW = 8
                , HEIGHT = arr.length - WINDOW + 1
                , WIDTH = arr[0].length - WINDOW + 1;
        int res = Integer.MAX_VALUE;
        char[] mark = new char[] {'B', 'W'};

        for (int i = 0 ; i < HEIGHT ; i++) {
            for (int j = 0 ; j < WIDTH ; j++) {
                int heightTo = i + WINDOW;
                int widthTo = j + WINDOW;

                int cnt = 0;

                for (int k = i; k < heightTo; k++) {
                    int bw = k % 2;
                    for (int l = j; l < widthTo; l++) {
                        if (mark[bw] != arr[k][l]) {
                            cnt++;
                        }
                        bw = (bw + 1) % 2;
                    }
                }
                res = Math.min(res, Math.min(cnt, 64 - cnt));
            }
        }

        return res;
    }
}
