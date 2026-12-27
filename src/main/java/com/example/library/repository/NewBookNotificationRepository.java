package com.example.library.repository;

import com.example.library.model.NewBookNotification;
import com.example.library.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface NewBookNotificationRepository extends JpaRepository<NewBookNotification, UUID> {
    @Query("select n from NewBookNotification n where n.status = :status order by n.createdAt limit 1")
    Optional<NewBookNotification> findFirstByStatusOrderByCreatedAt(NotificationStatus status);
}
