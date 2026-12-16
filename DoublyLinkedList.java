/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class DoublyLinkedList<T> {

    private static class Node<T> {
        T data;
        Node<T> previous;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addLast(T value) {

        Node<T> node = new Node<>(value);

        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.previous = tail;
            tail = node;
        }

        size++;
    }

    public boolean remove(Predicate<T> condition) {

        Node<T> current = head;

        while (current != null) {

            if (condition.test(current.data)) {

                if (current.previous == null) {
                    head = current.next;
                } else {
                    current.previous.next = current.next;
                }

                if (current.next == null) {
                    tail = current.previous;
                } else {
                    current.next.previous = current.previous;
                }

                size--;
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public List<T> toList() {

        List<T> result = new ArrayList<>();

        Node<T> current = head;

        while (current != null) {
            result.add(current.data);
            current = current.next;
        }

        return result;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}