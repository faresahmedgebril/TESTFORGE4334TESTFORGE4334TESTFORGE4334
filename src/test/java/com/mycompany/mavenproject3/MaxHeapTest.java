package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class MaxHeapTest {

    @Test
    void returnsValuesInDescendingPriorityOrder() {
        MaxHeap<Integer> heap = new MaxHeap<Integer>(Comparator.<Integer>naturalOrder());
        heap.offer(3);
        heap.offer(9);
        heap.offer(1);
        heap.offer(7);

        assertEquals(9, heap.peek());
        assertEquals(9, heap.poll());
        assertEquals(7, heap.poll());
        assertEquals(3, heap.poll());
        assertEquals(1, heap.poll());
        assertNull(heap.poll());
        assertTrue(heap.isEmpty());
    }

    @Test
    void supportsCustomPriorityComparators() {
        record Ticket(String key, int priority) {}
        MaxHeap<Ticket> heap = new MaxHeap<>(Comparator.comparingInt(Ticket::priority));
        heap.offer(new Ticket("low", 1));
        heap.offer(new Ticket("critical", 5));
        heap.offer(new Ticket("medium", 3));

        assertEquals("critical", heap.poll().key());
        assertEquals("medium", heap.poll().key());
        assertEquals("low", heap.poll().key());
    }

    @Test
    void rejectsNullComparatorAndNullItems() {
        assertThrows(IllegalArgumentException.class, () -> new MaxHeap<Integer>(null));
        MaxHeap<Integer> heap = new MaxHeap<Integer>(Comparator.<Integer>naturalOrder());
        assertThrows(IllegalArgumentException.class, () -> heap.offer(null));
    }
}
