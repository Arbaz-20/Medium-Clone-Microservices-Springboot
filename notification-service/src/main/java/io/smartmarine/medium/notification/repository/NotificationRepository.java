package io.smartmarine.medium.notification.repository;

import io.smartmarine.medium.notification.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    Page<Notification> findByUserId(UUID userId, Pageable pageable);
    long countByUserIdAndReadFalse(UUID userId);

    @Modifying
    @Query("update Notification n set n.read = true where n.userId = :userId and n.read = false")
    int markAllRead(@Param("userId") UUID userId);

    @Query("""
        select n from Notification n
        where n.userId = :userId
          and (:type is null or n.type = :type)
          and (:isRead is null or n.read = :isRead)
          and (:actorId is null or n.actorId = :actorId)
          and (:dateFrom is null or n.createdAt >= :dateFrom)
          and (:dateTo is null or n.createdAt <= :dateTo)
        """)
    Page<Notification> findFiltered(@Param("userId") UUID userId,
                                    @Param("type") Notification.Type type,
                                    @Param("isRead") Boolean isRead,
                                    @Param("actorId") UUID actorId,
                                    @Param("dateFrom") Instant dateFrom,
                                    @Param("dateTo") Instant dateTo,
                                    Pageable pageable);
}
