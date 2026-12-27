package com.example.library.controller;

import com.example.library.dto.CreateBookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@AllArgsConstructor
public class BookController {
    private final BookService bookService;

    @PostMapping
    public ResponseEntity<BookResponse> addBook(@Valid @RequestBody CreateBookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookService.create(
                                request.authorId(),
                                request.categoryId(),
                                request.title(),
                                request.numberOfPages()
                        )
                );
    }

    @GetMapping
    public ResponseEntity<Page<BookResponse>> getBooks(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(bookService.getBooks(pageable));
    }
}
