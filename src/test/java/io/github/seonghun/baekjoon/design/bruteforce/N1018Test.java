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

@DisplayName("[백준 1018] 체스판 다시 칠하기")
class N1018Test {

    @Test
    @DisplayName("예제 1")
    void example1() throws Exception {
        assertEquals("1", run("""
                8 8
                WBWBWBWB
                BWBWBWBW
                WBWBWBWB
                BWBBBWBW
                WBWBWBWB
                BWBWBWBW
                WBWBWBWB
                BWBWBWBW
                """));
    }

    @Test
    @DisplayName("예제 2")
    void example2() throws Exception {
        assertEquals("12", run("""
                10 13
                BBBBBBBBWBWBW
                BBBBBBBBBWBWB
                BBBBBBBBWBWBW
                BBBBBBBBBWBWB
                BBBBBBBBWBWBW
                BBBBBBBBBWBWB
                BBBBBBBBWBWBW
                BBBBBBBBBWBWB
                WWWWWWWWWWBWB
                WWWWWWWWWWBWB
                """));
    }

    @Test
    @DisplayName("예제 3")
    void example3() throws Exception {
        assertEquals("0", run("""
                8 8
                BWBWBWBW
                WBWBWBWB
                BWBWBWBW
                WBWBWBWB
                BWBWBWBW
                WBWBWBWB
                BWBWBWBW
                WBWBWBWB
                """));
    }

    @Test
    @DisplayName("예제 4")
    void example4() throws Exception {
        assertEquals("31", run("""
                9 23
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBB
                BBBBBBBBBBBBBBBBBBBBBBW
                """));
    }

    @Test
    @DisplayName("예제 5")
    void example5() throws Exception {
        assertEquals("0", run("""
                10 10
                BBBBBBBBBB
                BBWBWBWBWB
                BWBWBWBWBB
                BBWBWBWBWB
                BWBWBWBWBB
                BBWBWBWBWB
                BWBWBWBWBB
                BBWBWBWBWB
                BWBWBWBWBB
                BBBBBBBBBB
                """));
    }

    @Test
    @DisplayName("예제 6")
    void example6() throws Exception {
        assertEquals("2", run("""
                8 8
                WBWBWBWB
                BWBWBWBW
                WBWBWBWB
                BWBBBWBW
                WBWBWBWB
                BWBWBWBW
                WBWBWWWB
                BWBWBWBW
                """));
    }

    @Test
    @DisplayName("예제 7")
    void example7() throws Exception {
        assertEquals("15", run("""
                11 12
                BWWBWWBWWBWW
                BWWBWBBWWBWW
                WBWWBWBBWWBW
                BWWBWBBWWBWW
                WBWWBWBBWWBW
                BWWBWBBWWBWW
                WBWWBWBBWWBW
                BWWBWBWWWBWW
                WBWWBWBBWWBW
                BWWBWBBWWBWW
                WBWWBWBBWWBW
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
        URL classes = N1018.class.getProtectionDomain().getCodeSource().getLocation();

        try (URLClassLoader loader =
                     new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader())) {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(out, true));
            loader.loadClass(N1018.class.getName())
                  .getMethod("main", String[].class)
                  .invoke(null, (Object) new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return out.toString().trim();
    }
}
