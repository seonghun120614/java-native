package io.github.seonghun.livecoding.p03_minstack;

/**
 * [문제 03] Min Stack                                난이도 ★★☆☆☆ · 권장 15분
 *
 * <p>일반 스택 연산과 함께 "현재 스택의 최솟값" 을 반환하는 스택을 설계하라.
 *
 * <h3>조건</h3>
 * <ul>
 *   <li><b>모든 연산이 O(1)</b> 이어야 한다. (getMin 포함)</li>
 *   <li>빈 스택에 {@code pop / top / getMin} 을 호출하면 {@link java.util.NoSuchElementException} 을 던진다.</li>
 *   <li>값은 int 전체 범위. 같은 값이 여러 번 들어올 수 있다.</li>
 * </ul>
 *
 * <h3>예시</h3>
 * <pre>
 * push(5); push(3); push(3); push(7);
 * getMin() -> 3
 * pop()    -> 7
 * pop()    -> 3
 * getMin() -> 3   // 3 이 하나 더 남아 있음
 * pop()    -> 3
 * getMin() -> 5
 * </pre>
 */
public interface MinStack {

    void push(int x);

    /** 맨 위 원소를 제거하고 반환한다. */
    int pop();

    /** 맨 위 원소를 제거하지 않고 반환한다. */
    int top();

    /** 현재 스택의 최솟값. */
    int getMin();

    int size();

    default boolean isEmpty() {
        return size() == 0;
    }
}
