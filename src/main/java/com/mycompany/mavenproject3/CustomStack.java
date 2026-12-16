/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.util.Arrays;

public class CustomStack<T> {

    private Object[] elements = new Object[10];

    private int top = -1;

    public void push(T value) {

        if (top + 1 == elements.length) {
            elements = Arrays.copyOf(
                    elements,
                    elements.length * 2
            );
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

        if (isEmpty()) {
            return null;
        }

        return (T) elements[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public int size() {
        return top + 1;
    }
}