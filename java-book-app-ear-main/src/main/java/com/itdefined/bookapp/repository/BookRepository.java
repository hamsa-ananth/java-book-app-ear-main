package com.itdefined.bookapp.repository;

import com.itdefined.bookapp.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// ──────────────────────────────────────────────
// Spring Data JPA — auto-generates all CRUD queries
// No implementation needed, Spring creates it at runtime
// ──────────────────────────────────────────────
public interface BookRepository extends JpaRepository<Book, Long> {

    // Custom query: search by title or author (case-insensitive)
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);
}
