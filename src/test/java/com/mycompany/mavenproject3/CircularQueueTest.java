package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CircularQueueTest {

    @Test
    void maintainsFifoOrderWhenTheQueueWrapsAndGrows() {
        CircularQueue<Integer> queue = new CircularQueue<>(3);
        queue.enqueue(1);
        queue.enqueue(2);
        assertEquals(1, queue.dequeue());
        queue.enqueue(3);
        queue.enqueue(4);
        queue.enqueue(5);

        assertEquals(List.of(2, 3, 4, 5), queue.toList());
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertEquals(4, queue.dequeue());
        assertEquals(5, queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    @Test
    void rejectsInvalidCapacityAndNullValues() {
        assertThrows(IllegalArgumentException.class, () -> new CircularQueue<>(0));
        CircularQueue<String> queue = new CircularQueue<>(2);
        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(null));
    }

    @Test
    void returnsNullWhenDequeuingAnEmptyQueue() {
        CircularQueue<String> queue = new CircularQueue<>(2);
        assertNull(queue.dequeue());
        assertNull(queue.peek());
    }
}
