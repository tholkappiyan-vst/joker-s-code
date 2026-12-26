package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TrackEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackEnrollmentRepository extends JpaRepository<TrackEnrollment, Long> {

    Optional<TrackEnrollment> findByTrackIdAndCandidateId(Long trackId, Long candidateId);

    List<TrackEnrollment> findByCandidateId(Long candidateId);

    List<TrackEnrollment> findByTrackId(Long trackId);

    @Query("""
            SELECT te FROM TrackEnrollment te
            WHERE te.candidate.userId = :candidateId
            AND te.status = 'ACTIVE'
            ORDER BY te.enrolledAt DESC
            """)
    List<TrackEnrollment> findActiveByCandidateId(@Param("candidateId") Long candidateId);

    boolean existsByTrackIdAndCandidateId(Long trackId, Long candidateId);

    Optional<TrackEnrollment> findByTrackIdAndUserId(Long trackId, Long userId);

    Page<TrackEnrollment> findByUserIdAndStatus(Long userId, TrackEnrollment.EnrollmentStatus status, Pageable pageable);

    Page<TrackEnrollment> findByUserId(Long userId, Pageable pageable);
}