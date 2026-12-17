package io.github.seonghun.baekjoon.design.bruteforce;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 블랙잭</br>
 * https://acmicpc.net/problem/2231</br>
 * 1 ≤ N ≤ 1,000,000 = 10^6 </br>
 * ./gradlew test --tests '*N2231Test'
 *
 * @author seonghun120614@github.com
 * @since 26. 12. 17.
 */
public class N2231 {
    private static final BufferedReader BR =
            new BufferedReader(new InputStreamReader(System.in));

    public static void main(String[] args) throws IOException {
        int n = Integer.parseInt(BR.readLine()), i = 0;

        while (i < n) {
            if (n == bruteforce(i)) break;
            i++;
        }
        if (n == i)
            System.out.println(0);
        else
            System.out.println(i);
    }

    private static int bruteforce(int n) {
        int digitSum = Integer.toString(n)
                              .chars()
                              .map(c -> c - '0')
                              .sum();
        return digitSum + n;
    }
}
