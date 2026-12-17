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

@DisplayName("[백준 14888] 연산자 끼워넣기")
class N14888Test {

    @Test
    @DisplayName("예제 1")
    void example1() throws Exception {
        assertEquals("""
                30
                30""", run("""
                2
                5 6
                0 0 1 0
                """));
    }

    @Test
    @DisplayName("예제 2")
    void example2() throws Exception {
        assertEquals("""
                35
                17""", run("""
                3
                3 4 5
                1 0 1 0
                """));
    }

    @Test
    @DisplayName("예제 3")
    void example3() throws Exception {
        assertEquals("""
                54
                -24""", run("""
                6
                1 2 3 4 5 6
                2 1 1 1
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
        URL classes = N14888.class.getProtectionDomain().getCodeSource().getLocation();

        try (URLClassLoader loader =
                     new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader())) {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(out, true));
            loader.loadClass(N14888.class.getName())
                  .getMethod("main", String[].class)
                  .invoke(null, (Object) new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return out.toString().trim();
    }
}
