package io.github.seonghun.baekjoon.design.bruteforce;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("[백준 2231] 분해합")
class N2231Test {

    @Test
    @DisplayName("예제 1")
    void example1() throws Exception {
        assertEquals("198", run("""
                216
                """));
    }

    /**
     * 표준 입력으로 input 을 넣고 main 을 실행해 표준 출력을 반환한다.
     * static 필드로 만든 BufferedReader 는 클래스 로딩 시점의 System.in 에 고정되므로, 매번 새 클래스 로더로 로드한다.
     */
    private static String run(String input) throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        URL classes = N2231.class.getProtectionDomain().getCodeSource().getLocation();

        try (URLClassLoader loader =
                     new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader())) {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(out, true));
            loader.loadClass(N2231.class.getName())
                  .getMethod("main", String[].class)
                  .invoke(null, (Object) new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return out.toString().trim();
    }
}
