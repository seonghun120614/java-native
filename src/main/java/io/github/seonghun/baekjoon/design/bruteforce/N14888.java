package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

/**
 * 연산자 끼워넣기</br>
 * https://acmicpc.net/problem/14888</br>
 * </br>
 *
 * 2 ≤ N ≤ 11, 1 ≤ Ai ≤ 100
 *
 * 4(연산)^(10) < 2 * 10^8 </br>
 *
 * ./gradlew test --tests '*N14888Test'
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N14888 {
    private static final BufferedReader BR = new BufferedReader(new InputStreamReader(System.in));

    private static int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, n;
    private static int[] arr;

    public static void main(String[] args) throws IOException {
        n = Integer.parseInt(BR.readLine());
        arr = Arrays.stream(BR.readLine().split(" ")).mapToInt(Integer::parseInt).toArray();
        int[] operations = Arrays.stream(BR.readLine().split(" ")).mapToInt(Integer::parseInt).toArray();
        bruteforce(arr[0], 1, operations);
        System.out.println(max);
        System.out.println(min);
    }

    private static void bruteforce(int res, int ptr, int[] operations) {
        if (ptr == n-1) {
            for (int i = 0 ; i < operations.length ; i++) {
                if (operations[i] > 0) {
                    res = operate(res, i, arr[ptr]);
                    max = Math.max(max, res);
                    min = Math.min(min, res);
                    return;
                }
            }
        }

        for (int i = 0 ; i < operations.length ; i++) {
            if (operations[i] > 0) {
                operations[i] -= 1;
                bruteforce(operate(res, i, arr[ptr]), ptr+1, operations);
                operations[i]++;
            }
        }
    }

    // 0: +, 1: -, 2: x, 3: /
    private static int operate(int a, int opIdx, int b) {
        switch(opIdx) {
            case 0: return a + b;
            case 1: return a - b;
            case 2: return a * b;
            case 3: return a / b;
            default: throw new IllegalArgumentException();
        }
    }
}
