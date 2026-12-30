package com.example.library.service;

import com.example.library.dto.BookResponse;
import com.example.library.exception.AuthorNotFoundException;
import com.example.library.exception.BookAlreadyExistsException;
import com.example.library.exception.CategoryNotFoundException;
import com.example.library.model.*;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.CategoryRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@AllArgsConstructor
@Service
public class BookService {
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    @CacheEvict(value = "books", allEntries = true)
    @Transactional
    public BookResponse create(UUID authorId, UUID categoryId, String title, int numberOfPages) {
        if (bookRepository.existsByTitleAndAuthorId(title, authorId)) {
            throw new BookAlreadyExistsException("Book with title already exists.");
        }

        Author author = authorRepository.findById(authorId).orElseThrow(
                () -> new AuthorNotFoundException("Author not found")
        );

        Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new CategoryNotFoundException("Category not found")
        );

        Book book = bookRepository.saveAndFlush(
                new Book(
                        UUID.randomUUID(),
                        title,
                        category,
                        author,
                        numberOfPages
                ));
        log.info("Book {} added", book.getId());

        return BookResponse.from(book);
    }

    @Cacheable("books")
    public Page<BookResponse> getBooks(Pageable pageable) {
        return bookRepository.getBooks(pageable).map(BookResponse::from);
    }
}
