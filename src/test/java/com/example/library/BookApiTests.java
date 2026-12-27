package com.example.library;

import com.example.library.model.Author;
import com.example.library.model.Category;
import com.example.library.model.Role;
import com.example.library.model.User;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.CategoryRepository;
import com.example.library.repository.SubscriptionRepository;
import com.example.library.repository.UserRepository;
import com.example.library.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired AuthorRepository authors;
    @Autowired CategoryRepository categories;
    @Autowired SubscriptionRepository subscriptions;
    @Autowired BookRepository books;
    @Autowired TokenService tokens;

    String adminToken;
    String userToken;
    Author king;
    Author tolkien;
    Category horror;

    @BeforeEach
    void setUp() {
        subscriptions.deleteAll();
        books.deleteAll();
        users.deleteAll();
        authors.deleteAll();
        categories.deleteAll();
        adminToken = tokenFor("admin@example.com", Role.ADMIN);
        userToken = tokenFor("user@example.com", Role.USER);
        king = authors.save(new Author(UUID.randomUUID(), "King"));
        tolkien = authors.save(new Author(UUID.randomUUID(), "Tolkien"));
        horror = categories.save(new Category(UUID.randomUUID(), "Horror"));
    }

    @Test
    void adminAddsBook() throws Exception {
        addBook(adminToken, "It", king.getId(), 1138).andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("It"))
                .andExpect(jsonPath("$.author.name").value("King"))
                .andExpect(jsonPath("$.category.name").value("Horror"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void regularUserCannotAddBook() throws Exception {
        addBook(userToken, "It", king.getId(), 1138).andExpect(status().isForbidden());
    }

    @Test
    void titleIsUniquePerAuthor() throws Exception {
        addBook(adminToken, "It", king.getId(), 1138).andExpect(status().isCreated());
        addBook(adminToken, "It", king.getId(), 1138).andExpect(status().isConflict());
        addBook(adminToken, "It", tolkien.getId(), 100).andExpect(status().isCreated());
    }

    @Test
    void rejectsInvalidBook() throws Exception {
        addBook(adminToken, "It", king.getId(), 0).andExpect(status().isBadRequest());
        addBook(adminToken, " ", king.getId(), 10).andExpect(status().isBadRequest());
        addBook(adminToken, "It", UUID.randomUUID(), 10).andExpect(status().isNotFound());
    }

    private String tokenFor(String email, Role role) {
        User user = users.save(new User(UUID.randomUUID(), "Jan", "Kowalski", email, null, "hash", role, true));
        return tokens.createToken(user.getId());
    }

    private ResultActions addBook(String token, String title, UUID authorId, int pages) throws Exception {
        return mvc.perform(post("/api/books").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": "%s", "authorId": "%s", "categoryId": "%s", "numberOfPages": %d}
                        """.formatted(title, authorId, horror.getId(), pages)));
    }
}
