/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.util.ArrayList;
import java.util.List;

public class CircularQueue<T> {

    private final Object[] elements;

    private int front;
    private int size;

    public CircularQueue(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive."
            );
        }

        elements = new Object[capacity];
    }

    public void enqueue(T value) {

        if (size == elements.length) {

            elements[front] = null;
            front = (front + 1) % elements.length;

            size--;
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

        return value;
    }

    public List<T> toList() {

        List<T> result = new ArrayList<>();

        for (int i = 0; i < size; i++) {

            int index = (front + i) % elements.length;

            @SuppressWarnings("unchecked")
            T value = (T) elements[index];

            result.add(value);
        }

        return result;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}