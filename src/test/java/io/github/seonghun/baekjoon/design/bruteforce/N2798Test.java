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

@DisplayName("[백준 2798] 블랙잭")
class N2798Test {

    @Test
    @DisplayName("예제 1")
    void example1() throws Exception {
        assertEquals("21", run("""
                5 21
                5 6 7 8 9
                """));
    }

    @Test
    @DisplayName("예제 2")
    void example2() throws Exception {
        assertEquals("497", run("""
                10 500
                93 181 245 214 315 36 185 138 216 295
                """));
    }

    /**
     * 표준 입력으로 input 을 넣고 main 을 실행해 표준 출력을 반환한다.
     * N2798 의 static br 은 클래스 로딩 시점의 System.in 에 고정되므로, 매번 새 클래스 로더로 로드한다.
     */
    private static String run(String input) throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        URL classes = N2798.class.getProtectionDomain().getCodeSource().getLocation();

        try (URLClassLoader loader =
                     new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader())) {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(out, true));
            loader.loadClass(N2798.class.getName())
                  .getMethod("main", String[].class)
                  .invoke(null, (Object) new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return out.toString().trim();
    }
}
