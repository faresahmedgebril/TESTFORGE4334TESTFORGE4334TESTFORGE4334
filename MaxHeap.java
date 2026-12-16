/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MaxHeap<T> {

    private final List<T> heap;
    private final Comparator<T> comparator;
    public MaxHeap(Comparator<T> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException(
                    "Comparator cannot be null."
            );
        }

        this.comparator = comparator;
        this.heap = new ArrayList<>();
    }
    public void offer(T value) {

        if (value == null) {
            throw new IllegalArgumentException(
                    "Null values are not allowed."
            );
        }

        heap.add(value);

        int index = heap.size() - 1;

        while (index > 0) {

            int parent = (index - 1) / 2;

            if (comparator.compare(
                    heap.get(index),
                    heap.get(parent)
            ) <= 0) {
                break;
            }

            swap(index, parent);

            index = parent;
        }
    }
    public T poll() {

        if (heap.isEmpty()) {
            return null;
        }

        T maximum = heap.get(0);

        T last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {

            heap.set(0, last);

            heapify(0);
        }

        return maximum;
    }
    public T peek() {

        if (heap.isEmpty()) {
            return null;
        }

        return heap.get(0);
    }
    private void heapify(int index) {

        int largest = index;

        int left = (2 * index) + 1;

        int right = (2 * index) + 2;

        if (
                left < heap.size() &&
                comparator.compare(
                        heap.get(left),
                        heap.get(largest)
                ) > 0
        ) {
            largest = left;
        }

        if (
                right < heap.size() &&
                comparator.compare(
                        heap.get(right),
                        heap.get(largest)
                ) > 0
        ) {
            largest = right;
        }

        if (largest != index) {

            swap(index, largest);

            heapify(largest);
        }
    }
    private void swap(int first, int second) {

        T temp = heap.get(first);

        heap.set(first, heap.get(second));

        heap.set(second, temp);
    }
    public boolean isEmpty() {
        return heap.isEmpty();
    }
    public int size() {
        return heap.size();
    }
    public void clear() {
        heap.clear();
    }
    
}