package com.itdefined.bookapp.controller;

import com.itdefined.bookapp.model.Book;
import com.itdefined.bookapp.repository.BookRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookRepository repo;

    public BookController(BookRepository repo) {
        this.repo = repo;
    }

    // ──────────────────────────────────────────────
    // GET /books — list all books
    // ──────────────────────────────────────────────
    @GetMapping
    public List<Book> getAll() {
        return repo.findAll();
    }

    // ──────────────────────────────────────────────
    // GET /books/:id — get a single book
    // ──────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ──────────────────────────────────────────────
    // GET /books/search?q=clean — search by title or author
    // ──────────────────────────────────────────────
    @GetMapping("/search")
    public List<Book> search(@RequestParam String q) {
        return repo.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q);
    }

    // ──────────────────────────────────────────────
    // POST /books — create a new book
    // ──────────────────────────────────────────────
    @PostMapping
    public Book create(@RequestBody Book book) {
        return repo.save(book);
    }

    // ──────────────────────────────────────────────
    // PUT /books/:id — update an existing book
    // ──────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable Long id, @RequestBody Book updated) {
        return repo.findById(id).map(book -> {
            book.setTitle(updated.getTitle());
            book.setAuthor(updated.getAuthor());
            book.setIsbn(updated.getIsbn());
            book.setPages(updated.getPages());
            book.setYear(updated.getYear());
            return ResponseEntity.ok(repo.save(book));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ──────────────────────────────────────────────
    // DELETE /books/:id — delete a book
    // ──────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ──────────────────────────────────────────────
    // GET /books/count — total books in the database
    // ──────────────────────────────────────────────
    @GetMapping("/count")
    public Map<String, Long> count() {
        return Map.of("count", repo.count());
    }
}
