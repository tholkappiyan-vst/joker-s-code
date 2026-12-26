package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT n FROM Notification n WHERE n.user.userId = :userId ORDER BY n.createdAt DESC")
    Page<Notification> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.user.userId = :userId AND n.readAt IS NULL ORDER BY n.createdAt DESC")
    Page<Notification> findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.user.userId = :userId AND n.readAt IS NULL")
    Page<Notification> findByUserUserIdAndReadAtIsNull(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.user.userId = :userId")
    Page<Notification> findByUserUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.user.userId = :userId AND n.deliveryStatus = :deliveryStatus")
    List<Notification> findByUserIdAndDeliveryStatus(@Param("userId") Long userId, @Param("deliveryStatus") String deliveryStatus);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.readAt = :now WHERE n.notificationId = :notificationId AND n.user.userId = :userId")
    void markAsRead(@Param("notificationId") Long notificationId, @Param("userId") Long userId, @Param("now") Instant now);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.deliveryStatus = 'SENT', n.deliveredAt = :now WHERE n.notificationId = :notificationId")
    void markAsDelivered(@Param("notificationId") Long notificationId, @Param("now") Instant now);
}
