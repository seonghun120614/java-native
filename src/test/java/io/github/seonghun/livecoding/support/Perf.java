package io.github.seonghun.livecoding.support;

import org.junit.jupiter.api.function.ThrowingSupplier;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

/**
 * 시간복잡도 검사용 헬퍼.
 * 입력 크기를 "목표 복잡도면 수백 ms, 한 단계 나쁜 복잡도면 수십 초 이상" 이 되도록 잡아 두었다.
 * 제한 시간은 JIT 워밍업/느린 머신을 고려해 넉넉하게 설정.
 */
public final class Perf {

    private Perf() {
    }

    public static <T> T within(long millis, String expectedComplexity, ThrowingSupplier<T> body) {
        return assertTimeoutPreemptively(Duration.ofMillis(millis), body,
                () -> "제한 시간 " + millis + "ms 초과 — 목표 복잡도 " + expectedComplexity + " 를 만족하는지 확인하세요.");
    }

    public static void within(long millis, String expectedComplexity, Runnable body) {
        within(millis, expectedComplexity, () -> {
            body.run();
            return null;
        });
    }
}
