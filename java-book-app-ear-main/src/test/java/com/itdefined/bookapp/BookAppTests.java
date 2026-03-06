package com.itdefined.bookapp;

import com.itdefined.bookapp.model.Book;
import com.itdefined.bookapp.repository.BookRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BookAppTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookRepository repo;

    @BeforeEach
    void cleanDb() {
        repo.deleteAll();
    }

    // ──────────────────────────────────────────────
    // DevOps endpoints
    // ──────────────────────────────────────────────

    @Test
    @Order(1)
    void healthzReturnsOk() throws Exception {
        mvc.perform(get("/healthz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    @Order(2)
    void pingReturnsPong() throws Exception {
        mvc.perform(get("/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("pong")));
    }

    @Test
    @Order(3)
    void infoReturnsAppName() throws Exception {
        mvc.perform(get("/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app").value("java-book-app"));
    }

    // ──────────────────────────────────────────────
    // CRUD operations
    // ──────────────────────────────────────────────

    @Test
    @Order(4)
    void createBook() throws Exception {
        mvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"title":"Clean Code","author":"Robert C. Martin","isbn":"9780132350884","pages":464,"year":2008}
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @Order(5)
    void listBooks() throws Exception {
        // Seed two books
        repo.save(new Book("Book A", "Author A", "111", 100, 2020));
        repo.save(new Book("Book B", "Author B", "222", 200, 2021));

        mvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @Order(6)
    void getBookById() throws Exception {
        Book saved = repo.save(new Book("Test Book", "Test Author", "333", 150, 2022));

        mvc.perform(get("/books/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Book"));
    }

    @Test
    @Order(7)
    void getBookNotFound() throws Exception {
        mvc.perform(get("/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(8)
    void searchBooks() throws Exception {
        repo.save(new Book("Clean Code", "Robert Martin", "111", 464, 2008));
        repo.save(new Book("Dirty Hands", "Someone Else", "222", 200, 2010));

        mvc.perform(get("/books/search?q=clean"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    @Order(9)
    void updateBook() throws Exception {
        Book saved = repo.save(new Book("Old Title", "Author", "444", 100, 2020));

        mvc.perform(put("/books/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"title":"New Title","author":"Author","isbn":"444","pages":100,"year":2021}
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.year").value(2021));
    }

    @Test
    @Order(10)
    void deleteBook() throws Exception {
        Book saved = repo.save(new Book("To Delete", "Author", "555", 100, 2020));

        mvc.perform(delete("/books/" + saved.getId()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/books/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(11)
    void countBooks() throws Exception {
        repo.save(new Book("Book 1", "Author", "111", 100, 2020));
        repo.save(new Book("Book 2", "Author", "222", 200, 2021));

        mvc.perform(get("/books/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2));
    }
}
