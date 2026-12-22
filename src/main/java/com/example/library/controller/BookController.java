package com.example.library.controller;

import com.example.library.service.CatalogService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
@RestController
@RequestMapping("/api")
public class BookController {
    private final CatalogService catalog;
    public BookController(CatalogService catalog) { this.catalog = catalog; }

    public record Input(@NotBlank String isbn, @NotBlank String title, @NotEmpty Set<@NotNull Long> authorIds) {}
    public record Name(@NotBlank String name) {}
    public record Copy(@NotNull Long bookId, @NotBlank String barcode) {}

    @GetMapping("/books")
    public List<CatalogService.View> list(@RequestParam(defaultValue = "") String q,
                                          @RequestParam(defaultValue = "0") @Min(0) int page) {
        return catalog.search(q, page);
    }

    @GetMapping("/books/{id}")
    public CatalogService.View get(@PathVariable Long id) { return catalog.get(id); }

    @PostMapping("/books")
    public CatalogService.View create(@Valid @RequestBody Input input) {
        return catalog.save(null, input.isbn(), input.title(), input.authorIds());
    }

    @PutMapping("/books/{id}")
    public CatalogService.View edit(@PathVariable Long id, @Valid @RequestBody Input input) {
        return catalog.save(id, input.isbn(), input.title(), input.authorIds());
    }

    @DeleteMapping("/books/{id}")
    public void delete(@PathVariable Long id) { catalog.delete(id); }

    @PostMapping("/authors")
    public Long author(@Valid @RequestBody Name input) { return catalog.author(input.name()); }

    @DeleteMapping("/authors/{id}")
    public void remove(@PathVariable Long id) { catalog.removeAuthor(id); }

    @PostMapping("/copies")
    public Long copy(@Valid @RequestBody Copy input) { return catalog.addCopy(input.bookId(), input.barcode()); }

    @DeleteMapping("/copies/{id}")
    public void retire(@PathVariable Long id) { catalog.retire(id); }
}
