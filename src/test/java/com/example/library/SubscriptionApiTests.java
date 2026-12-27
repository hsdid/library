package com.example.library;

import com.example.library.model.Author;
import com.example.library.model.Category;
import com.example.library.model.Role;
import com.example.library.model.Subscription;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SubscriptionApiTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired AuthorRepository authors;
    @Autowired CategoryRepository categories;
    @Autowired SubscriptionRepository subscriptions;
    @Autowired BookRepository books;
    @Autowired TokenService tokens;

    User user;
    String token;
    Author king;
    Category horror;
    Category fantasy;

    @BeforeEach
    void setUp() {
        subscriptions.deleteAll();
        books.deleteAll();
        users.deleteAll();
        authors.deleteAll();
        categories.deleteAll();
        user = users.save(new User(UUID.randomUUID(), "Jan", "Kowalski", "jan@example.com", "Gdansk", "hash", Role.USER, true));
        token = tokens.createToken(user.getId());
        king = authors.save(new Author(UUID.randomUUID(), "King"));
        horror = categories.save(new Category(UUID.randomUUID(), "Horror"));
        fantasy = categories.save(new Category(UUID.randomUUID(), "Fantasy"));
    }

    @Test
    void allowsDifferentCombinationsForSameUser() throws Exception {
        subscribe(king.getId(), null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(user.getId().toString()));
        subscribe(null, horror.getId()).andExpect(status().isCreated());
        subscribe(king.getId(), horror.getId()).andExpect(status().isCreated());
        subscribe(king.getId(), fantasy.getId()).andExpect(status().isCreated());
    }

    @Test
    void rejectsDuplicates() throws Exception {
        UUID[][] cases = {
                {king.getId(), null}, {null, horror.getId()}, {king.getId(), horror.getId()}
        };
        for (UUID[] c : cases) {
            subscribe(c[0], c[1]).andExpect(status().isCreated());
            subscribe(c[0], c[1]).andExpect(status().isConflict());
        }
    }

    @Test
    void rejectsEmptySubscriptionAndUnknownIds() throws Exception {
        subscribe(null, null).andExpect(status().isBadRequest());
        subscribe(UUID.randomUUID(), null).andExpect(status().isNotFound());
        subscribe(null, UUID.randomUUID()).andExpect(status().isNotFound());
    }

    @Test
    void requiresToken() throws Exception {
        mvc.perform(post("/api/subscriptions").contentType(MediaType.APPLICATION_JSON)
                .content("{\"authorId\": \"%s\"}".formatted(king.getId())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void databaseRejectsDuplicateEvenWithoutServiceCheck() {
        subscriptions.saveAndFlush(new Subscription(UUID.randomUUID(), king, null, user));
        assertThatThrownBy(() ->
                subscriptions.saveAndFlush(new Subscription(UUID.randomUUID(), king, null, user))
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void concurrentRequestsCreateOneSubscription() throws Exception {
        int threads = 8;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    MockHttpServletResponse response = subscribe(king.getId(), null).andReturn().getResponse();
                    if (response.getStatus() == 409) {
                        assertThat(response.getContentAsString()).contains("Subscription already exists");
                    }
                    return response.getStatus();
                }));
            }
            start.countDown();

            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }
            assertThat(statuses).containsOnly(201, 409).containsOnlyOnce(201);
            assertThat(subscriptions.count()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    private ResultActions subscribe(UUID authorId, UUID categoryId) throws Exception {
        return mvc.perform(post("/api/subscriptions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"authorId\": %s, \"categoryId\": %s}".formatted(json(authorId), json(categoryId))));
    }

    private static String json(UUID id) {
        return id == null ? "null" : "\"" + id + "\"";
    }
}
