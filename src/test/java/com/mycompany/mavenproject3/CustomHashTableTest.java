package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomHashTableTest {

    private record CollisionKey(String value) {
        @Override
        public int hashCode() {
            return 7;
        }
    }

    @Test
    void handlesCollisionsUpdatesAndRemoval() {
        CustomHashTable<CollisionKey, String> table = new CustomHashTable<>();
        CollisionKey first = new CollisionKey("first");
        CollisionKey second = new CollisionKey("second");

        table.put(first, "one");
        table.put(second, "two");

        assertEquals("one", table.get(first));
        assertEquals("two", table.get(second));
        assertTrue(table.containsKey(second));

        table.put(first, "updated");
        assertEquals("updated", table.get(first));
        assertEquals("updated", table.remove(first));
        assertFalse(table.containsKey(first));
        assertEquals(1, table.size());
    }

    @Test
    void resizesWithoutLosingEntries() {
        CustomHashTable<Integer, String> table = new CustomHashTable<>();
        for (int i = 0; i < 100; i++) {
            table.put(i, "value-" + i);
        }

        for (int i = 0; i < 100; i++) {
            assertEquals("value-" + i, table.get(i));
        }
        assertEquals(100, table.size());
        assertTrue(table.capacity() > 16);
    }

    @Test
    void rejectsNullKeysAndValues() {
        CustomHashTable<String, String> table = new CustomHashTable<>();
        assertThrows(IllegalArgumentException.class, () -> table.put(null, "value"));
        assertThrows(IllegalArgumentException.class, () -> table.put("key", null));
    }
}
