package com.mycompany.tamanku.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pengujian pengamanan password pada {@link PasswordHasher}. */
public class PasswordHasherTest {

    @Test
    void passwordBenarCocokDenganHash() {
        String hash = PasswordHasher.hash("rahasia123");
        assertTrue(PasswordHasher.cocok("rahasia123", hash));
    }

    @Test
    void passwordSalahTidakCocok() {
        String hash = PasswordHasher.hash("rahasia123");
        assertFalse(PasswordHasher.cocok("rahasia124", hash));
    }

    @Test
    void hashTidakMenyimpanPasswordAsli() {
        String hash = PasswordHasher.hash("rahasia123");
        assertFalse(hash.contains("rahasia123"));
    }

    @Test
    void passwordSamaMenghasilkanHashBerbeda() {
        // salt acak membuat hash dua kali berbeda, tetapi keduanya tetap cocok
        String hash1 = PasswordHasher.hash("sama");
        String hash2 = PasswordHasher.hash("sama");
        assertNotEquals(hash1, hash2);
        assertTrue(PasswordHasher.cocok("sama", hash1));
        assertTrue(PasswordHasher.cocok("sama", hash2));
    }

    @Test
    void formatHashRusakDianggapTidakCocok() {
        assertFalse(PasswordHasher.cocok("abc", null));
        assertFalse(PasswordHasher.cocok("abc", ""));
        assertFalse(PasswordHasher.cocok("abc", "bukanhash"));
        assertFalse(PasswordHasher.cocok("abc", "zzzz:yyyy"));
        assertFalse(PasswordHasher.cocok("abc", "a:b:c"));
    }
}