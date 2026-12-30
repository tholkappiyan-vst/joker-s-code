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

    @Query("SELECT te FROM TrackEnrollment te WHERE te.track.trackId = :trackId AND te.candidate.userId = :candidateId")
    Optional<TrackEnrollment> findByTrackIdAndCandidateId(@Param("trackId") Long trackId, @Param("candidateId") Long candidateId);

    @Query("SELECT te FROM TrackEnrollment te WHERE te.candidate.userId = :candidateId")
    List<TrackEnrollment> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT te FROM TrackEnrollment te WHERE te.track.trackId = :trackId")
    List<TrackEnrollment> findByTrackId(@Param("trackId") Long trackId);

    @Query("""
            SELECT te FROM TrackEnrollment te
            WHERE te.candidate.userId = :candidateId
            AND te.status = 'ACTIVE'
            ORDER BY te.enrolledAt DESC
            """)
    List<TrackEnrollment> findActiveByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT CASE WHEN COUNT(te) > 0 THEN true ELSE false END FROM TrackEnrollment te WHERE te.track.trackId = :trackId AND te.candidate.userId = :candidateId")
    boolean existsByTrackIdAndCandidateId(@Param("trackId") Long trackId, @Param("candidateId") Long candidateId);

    @Query("SELECT te FROM TrackEnrollment te WHERE te.track.trackId = :trackId AND te.candidate.userId = :userId")
    Optional<TrackEnrollment> findByTrackIdAndUserId(@Param("trackId") Long trackId, @Param("userId") Long userId);

    @Query("SELECT te FROM TrackEnrollment te WHERE te.candidate.userId = :userId AND te.status = :status")
    Page<TrackEnrollment> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") TrackEnrollment.EnrollmentStatus status, Pageable pageable);

    @Query("SELECT te FROM TrackEnrollment te WHERE te.candidate.userId = :userId")
    Page<TrackEnrollment> findByUserId(@Param("userId") Long userId, Pageable pageable);
}
