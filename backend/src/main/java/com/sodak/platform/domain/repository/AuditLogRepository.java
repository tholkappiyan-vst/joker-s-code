package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByActorUserIdOrderByCreatedAtDesc(Long actorUserId, Pageable pageable);

    Page<AuditLog> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(String targetType, String targetId, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.actor.userId = :actorId AND a.createdAt >= :from AND a.createdAt <= :to ORDER BY a.createdAt DESC")
    List<AuditLog> findByActorAndDateRange(@Param("actorId") Long actorId, @Param("from") Instant from, @Param("to") Instant to);

    Page<AuditLog> findByActionAndTargetType(String action, String targetType, Pageable pageable);

    Page<AuditLog> findByAction(String action, Pageable pageable);

    Page<AuditLog> findByTargetType(String targetType, Pageable pageable);
}