package com.example.library;

import com.example.library.exception.Errors;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ErrorsTest {
    @Test void exposesProblemDetails() {
        assertEquals(404, new Errors().missing().getStatus());
        assertEquals(409, new Errors().conflict(new IllegalStateException("late")).getStatus());
    }
}
