package com.example.library;

import com.example.library.controller.BookController;
import com.example.library.repository.MemoryCatalog;
import com.example.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
@WebMvcTest(BookController.class)
@Import({BookService.class, MemoryCatalog.class})
class WebTest {
    @Test void filters(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/api/books?q=du")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Dune"))
            .andExpect(jsonPath("$.length()").value(1));
    }
}
