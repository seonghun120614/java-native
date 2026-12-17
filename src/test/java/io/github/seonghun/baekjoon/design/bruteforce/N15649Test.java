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

@DisplayName("[백준 15649] N과 M (1)")
class N15649Test {

    @Test
    @DisplayName("예제 1")
    void example1() throws Exception {
        assertEquals("""
                1
                2
                3""", run("""
                3 1
                """));
    }

    @Test
    @DisplayName("예제 2")
    void example2() throws Exception {
        assertEquals("""
                1 2
                1 3
                1 4
                2 1
                2 3
                2 4
                3 1
                3 2
                3 4
                4 1
                4 2
                4 3""", run("""
                4 2
                """));
    }

    @Test
    @DisplayName("예제 3")
    void example3() throws Exception {
        assertEquals("""
                1 2 3 4
                1 2 4 3
                1 3 2 4
                1 3 4 2
                1 4 2 3
                1 4 3 2
                2 1 3 4
                2 1 4 3
                2 3 1 4
                2 3 4 1
                2 4 1 3
                2 4 3 1
                3 1 2 4
                3 1 4 2
                3 2 1 4
                3 2 4 1
                3 4 1 2
                3 4 2 1
                4 1 2 3
                4 1 3 2
                4 2 1 3
                4 2 3 1
                4 3 1 2
                4 3 2 1""", run("""
                4 4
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
        URL classes = N15649.class.getProtectionDomain().getCodeSource().getLocation();

        try (URLClassLoader loader =
                     new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader())) {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(out, true));
            loader.loadClass(N15649.class.getName())
                  .getMethod("main", String[].class)
                  .invoke(null, (Object) new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        // 백준 채점과 같이 줄 끝 공백은 무시한다.
        return out.toString().replaceAll("(?m)[ \\t]+$", "").trim();
    }
}
