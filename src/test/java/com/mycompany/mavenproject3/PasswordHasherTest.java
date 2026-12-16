package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashesAndVerifiesTheOriginalPassword() {
        String hash = PasswordHasher.hash("StrongPass123");
        assertNotEquals("StrongPass123", hash);
        assertTrue(PasswordHasher.verify("StrongPass123", hash));
        assertFalse(PasswordHasher.verify("WrongPass123", hash));
    }

    @Test
    void usesADifferentSaltForEachHash() {
        String first = PasswordHasher.hash("StrongPass123");
        String second = PasswordHasher.hash("StrongPass123");
        assertNotEquals(first, second);
        assertTrue(PasswordHasher.verify("StrongPass123", first));
        assertTrue(PasswordHasher.verify("StrongPass123", second));
    }

    @Test
    void rejectsWeakPasswordsAndMalformedHashes() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("short"));
        assertFalse(PasswordHasher.verify("StrongPass123", "not-a-hash"));
    }
}
