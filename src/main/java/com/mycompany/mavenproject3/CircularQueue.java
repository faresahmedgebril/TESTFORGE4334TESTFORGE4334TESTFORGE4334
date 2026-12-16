package com.mycompany.mavenproject3;

import java.util.ArrayList;
import java.util.List;

public class CircularQueue<T> {

    private Object[] elements;
    private int front;
    private int size;

    public CircularQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        elements = new Object[capacity];
    }

    public void enqueue(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Null values are not allowed.");
        }
        if (size == elements.length) {
            grow();
        }

        int rear = (front + size) % elements.length;
        elements[rear] = value;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }

        T value = (T) elements[front];
        elements[front] = null;
        front = (front + 1) % elements.length;
        size--;

        if (size == 0) {
            front = 0;
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        return isEmpty() ? null : (T) elements[front];
    }

    public List<T> toList() {
        List<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            int index = (front + i) % elements.length;
            @SuppressWarnings("unchecked")
            T value = (T) elements[index];
            result.add(value);
        }
        return result;
    }

    private void grow() {
        Object[] expanded = new Object[elements.length * 2];
        for (int i = 0; i < size; i++) {
            expanded[i] = elements[(front + i) % elements.length];
        }
        elements = expanded;
        front = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return elements.length;
    }
}
