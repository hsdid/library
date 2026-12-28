package com.example.library.repository;

import com.example.library.model.Subscription;
import com.example.library.notification.UserBookRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    @Query("""
            select count(s) > 0 from Subscription s
            where s.user.id = :userId
              and s.author.id is not distinct from :authorId
              and s.category.id is not distinct from :categoryId
            """)
    boolean exists(UUID userId, UUID authorId, UUID categoryId);

    @Query(""" 
            select distinct s.user.id from Subscription s
            join Book b on s.author.id = b.author.id or s.category.id = b.category.id
            where  b.createdAt >= :from and b.createdAt <:to
            and (:lastUserId is null or s.user.id > :lastUserId)
            order by s.user.id
            limit :limit
            """)
    List<UUID> findUserIdsWithNewBooks(Instant from, Instant to, UUID lastUserId, int limit);

    @Query(""" 
            select distinct new com.example.library.notification.UserBookRow(s.user.id, u.email,b.id, b.title, a.name, c.name)
            from Subscription s join s.user u, Book b join b.author a join b.category c
            where u.id in :userIds
            and  b.createdAt >= :from and b.createdAt <:to
            and (s.author.id = a.id or s.category.id = c.id)
            """)
    List<UserBookRow> findUserBookRows(Instant from, Instant to, List<UUID> userIds);

    long deleteByIdAndUserId(UUID subscriptionId, UUID userId);

    @EntityGraph(attributePaths = {"author", "category", "user"})
    Page<Subscription> findByUserId(UUID userId, Pageable pageable);
}
