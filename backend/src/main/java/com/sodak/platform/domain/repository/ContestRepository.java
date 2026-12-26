package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Contest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContestRepository extends JpaRepository<Contest, Long>, JpaSpecificationExecutor<Contest> {

    List<Contest> findByAuthorId(Long authorId);

    Page<Contest> findByAuthorId(Long authorId, Pageable pageable);

    Page<Contest> findByAuthorUserId(Long userId, Pageable pageable);

    @Query("""
            SELECT c FROM Contest c
            WHERE c.isPublic = true
            AND c.status IN ('SCHEDULED', 'RUNNING', 'COMPLETED')
            ORDER BY c.startTime ASC
            """)
    Page<Contest> findPublicContests(Pageable pageable);

    @Query("""
            SELECT c FROM Contest c
            WHERE c.status = 'RUNNING'
            ORDER BY c.startTime ASC
            """)
    List<Contest> findRunningContests();

    @Query("""
            SELECT c FROM Contest c
            WHERE c.status = 'SCHEDULED' AND c.startTime <= :now
            """)
    List<Contest> findContestsToStart(@Param("now") Instant now);

    @Query("""
            SELECT c FROM Contest c
            WHERE c.status = 'RUNNING' AND c.endTime <= :now
            """)
    List<Contest> findContestsToEnd(@Param("now") Instant now);
}