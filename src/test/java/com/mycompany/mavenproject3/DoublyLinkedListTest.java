package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DoublyLinkedListTest {

    @Test
    void addsAtBothEndsAndPreservesOrder() {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("second");
        list.addFirst("first");
        list.addLast("third");

        assertEquals(List.of("first", "second", "third"), list.toList());
        assertEquals(3, list.size());
    }

    @Test
    void removesMatchingNodesAndMaintainsLinks() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        list.addLast(1);
        list.addLast(2);
        list.addLast(3);

        assertTrue(list.remove(value -> value == 2));
        assertEquals(List.of(1, 3), list.toList());
        assertEquals(1, list.removeFirst());
        assertEquals(3, list.removeFirst());
        assertTrue(list.isEmpty());
    }

    @Test
    void supportsIndexedReadsFromEitherEnd() {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("A");
        list.addLast("B");
        list.addLast("C");
        list.addLast("D");

        assertEquals("A", list.get(0));
        assertEquals("D", list.get(3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(4));
    }
}
