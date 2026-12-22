package com.example.library;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
class PasswordTest {
    @Test void verifiesSaltedHash() {
        var encoder = new BCryptPasswordEncoder();
        var hash = encoder.encode("sample");
        assertNotEquals("sample", hash);
        assertTrue(encoder.matches("sample", hash));
        assertFalse(encoder.matches("wrong", hash));
    }
}
