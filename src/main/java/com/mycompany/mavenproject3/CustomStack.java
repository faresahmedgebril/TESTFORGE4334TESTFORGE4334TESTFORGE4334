package com.mycompany.mavenproject3;

import java.util.Arrays;

public class CustomStack<T> {

    private Object[] elements = new Object[10];
    private int top = -1;

    public void push(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Null values are not allowed.");
        }

        if (top + 1 == elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        elements[++top] = value;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) {
            return null;
        }

        T result = (T) elements[top];
        elements[top--] = null;
        return result;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        return isEmpty() ? null : (T) elements[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public int size() {
        return top + 1;
    }

    public void clear() {
        Arrays.fill(elements, null);
        top = -1;
    }
}
