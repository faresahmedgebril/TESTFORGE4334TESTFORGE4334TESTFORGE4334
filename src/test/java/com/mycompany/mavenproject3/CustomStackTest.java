package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomStackTest {

    @Test
    void followsLastInFirstOutOrder() {
        CustomStack<String> stack = new CustomStack<>();
        stack.push("create");
        stack.push("rename");
        stack.push("archive");

        assertEquals("archive", stack.peek());
        assertEquals("archive", stack.pop());
        assertEquals("rename", stack.pop());
        assertEquals("create", stack.pop());
        assertTrue(stack.isEmpty());
        assertNull(stack.pop());
    }

    @Test
    void growsWhenMoreThanInitialCapacityIsPushed() {
        CustomStack<Integer> stack = new CustomStack<>();
        for (int i = 0; i < 35; i++) {
            stack.push(i);
        }

        assertEquals(35, stack.size());
        assertEquals(34, stack.pop());
    }

    @Test
    void rejectsNullAndCanBeCleared() {
        CustomStack<String> stack = new CustomStack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        stack.push("entry");
        stack.clear();
        assertTrue(stack.isEmpty());
    }
}
