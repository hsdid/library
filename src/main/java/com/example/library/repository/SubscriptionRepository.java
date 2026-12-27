package com.example.library.repository;

import com.example.library.model.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.relational.core.sql.In;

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
            where (s.author.id =:authorId or s.category.id = :categoryId)
            and (:lastUserId is null or s.user.id > :lastUserId)
            order by s.user.id
            limit :limit
            """)
    List<UUID> findUsersIdsThatSubscribeAuthorOrCategory(UUID authorId, UUID categoryId, UUID lastUserId, int limit);

    long deleteByIdAndUserId(UUID subscriptionId, UUID userId);

    @EntityGraph(attributePaths = {"author", "category", "user"})
    Page<Subscription> findByUserId(UUID userId, Pageable pageable);
}
