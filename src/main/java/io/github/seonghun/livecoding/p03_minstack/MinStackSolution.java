package io.github.seonghun.livecoding.p03_minstack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public class MinStackSolution implements MinStack {
    private final Deque<Integer> stack = new ArrayDeque<>();
    private final Deque<Integer> mins = new ArrayDeque<>();

    @Override
    public void push(int x) {
        Integer min = (mins.peek() != null) ? Math.min(mins.peek(), x)
                                            : x;
        stack.push(x);
        mins.push(min);
    }

    @Override
    public int pop() {
        if (stack.isEmpty())
            throw new NoSuchElementException();
        mins.pop();
        return stack.pop();
    }

    @Override
    public int top() {
        if (stack.isEmpty())
            throw new NoSuchElementException();
        return stack.peek();
    }

    @Override
    public int getMin() {
        if (mins.isEmpty())
            throw new NoSuchElementException();
        return mins.peek();
    }

    @Override
    public int size() {
        return stack.size();
    }
}
