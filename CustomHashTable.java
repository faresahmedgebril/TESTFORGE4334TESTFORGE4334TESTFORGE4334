/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

public class CustomHashTable<K, V> {

    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashTable() {
        buckets = (Entry<K, V>[]) new Entry[16];
    }

    private int index(K key) {
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    public void put(K key, V value) {

        if (key == null) {
            throw new IllegalArgumentException("Null keys are not supported.");
        }

        int index = index(key);

        Entry<K, V> current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                current.value = value;
                return;
            }

            current = current.next;
        }

        Entry<K, V> entry = new Entry<>(key, value);

        entry.next = buckets[index];
        buckets[index] = entry;

        size++;

        if ((double) size / buckets.length > 0.75) {
            resize();
        }
    }

    public V get(K key) {

        if (key == null) return null;

        Entry<K, V> current = buckets[index(key)];

        while (current != null) {

            if (current.key.equals(key)) {
                return current.value;
            }

            current = current.next;
        }

        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public V remove(K key) {

        if (key == null) return null;

        int index = index(key);

        Entry<K, V> current = buckets[index];
        Entry<K, V> previous = null;

        while (current != null) {

            if (current.key.equals(key)) {

                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }

                size--;

                return current.value;
            }

            previous = current;
            current = current.next;
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {

        Entry<K, V>[] old = buckets;

        buckets = (Entry<K, V>[]) new Entry[old.length * 2];

        size = 0;

        for (Entry<K, V> bucket : old) {

            Entry<K, V> current = bucket;

            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }

    public void clear() {

        @SuppressWarnings("unchecked")
        Entry<K, V>[] empty = (Entry<K, V>[]) new Entry[16];

        buckets = empty;
        size = 0;
    }

    public int size() {
        return size;
    }
}