package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {
    boolean existsByTitleAndAuthorId(String title, UUID authorId);

    @Query("""
                select b from Book b join fetch b.author join fetch b.category
            """)
    Page<Book> getBooks(Pageable pageable);
}
