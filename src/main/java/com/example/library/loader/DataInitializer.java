package com.example.library.loader;

import com.example.library.model.*;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.CategoryRepository;
import com.example.library.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class DataInitializer {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final PasswordEncoder passwordEncoder;
    private final BookRepository bookRepository;

   // @PostConstruct
    private void init() {
        userRepository.saveAndFlush(new User(
                UUID.randomUUID(), "admin", "admin", "admin@example.com", null,
                passwordEncoder.encode("admin"), Role.ADMIN, true
        ));

        Author author1 = authorRepository.saveAndFlush(
                new Author(UUID.randomUUID(), "Stephen Kinga")
        );

        Author author2 = authorRepository.saveAndFlush(
                new Author(UUID.randomUUID(), "Harlan Coben")
        );

        Author author3 = authorRepository.saveAndFlush(
                new Author(UUID.randomUUID(), "Andrzej Sapkowski")
        );

        Author author4 = authorRepository.saveAndFlush(
                new Author(UUID.randomUUID(), "Colleen Hoover")
        );

        Category category1 = categoryRepository.saveAndFlush(
                new Category(UUID.randomUUID(), "Thriller")
        );
        Category category2 = categoryRepository.saveAndFlush(
                new Category(UUID.randomUUID(), "Fantastyka")
        );
        Category category3 = categoryRepository.saveAndFlush(
                new Category(UUID.randomUUID(), "Horror")
        );
        Category category4 = categoryRepository.saveAndFlush(
                new Category(UUID.randomUUID(), "Romans")
        );

        bookRepository.saveAndFlush(new Book(
                UUID.randomUUID(),
                "Ostatnie życzenie",
                category2,
                author3,
                500
        ));
        bookRepository.saveAndFlush(new Book(
                UUID.randomUUID(),
                "Lśnienie",
                category3,
                author1,
                500
        ));
    }
}
