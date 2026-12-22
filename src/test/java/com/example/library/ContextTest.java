package com.example.library;

import com.example.library.service.BookService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
class ContextTest {
    @Test void serviceIsSharedWithinContext() {
        try (var context = new AnnotationConfigApplicationContext(LibraryApplication.class)) {
            assertSame(context.getBean(BookService.class), context.getBean(BookService.class));
        }
    }
}
