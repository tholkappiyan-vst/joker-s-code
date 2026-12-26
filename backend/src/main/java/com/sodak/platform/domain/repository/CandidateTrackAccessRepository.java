package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.CandidateTrackAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateTrackAccessRepository extends JpaRepository<CandidateTrackAccess, Long> {

    @Query("SELECT cta FROM CandidateTrackAccess cta WHERE cta.candidate.userId = :candidateId AND cta.track.trackId = :trackId")
    Optional<CandidateTrackAccess> findByCandidateIdAndTrackId(@Param("candidateId") Long candidateId, @Param("trackId") Long trackId);

    @Query("SELECT cta FROM CandidateTrackAccess cta WHERE cta.candidate.userId = :candidateId")
    List<CandidateTrackAccess> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT cta FROM CandidateTrackAccess cta WHERE cta.track.trackId = :trackId")
    List<CandidateTrackAccess> findByTrackId(@Param("trackId") Long trackId);

    @Query("SELECT cta FROM CandidateTrackAccess cta WHERE cta.candidate.userId = :candidateId AND cta.track.trackId = :trackId AND cta.revokedAt IS NULL AND (cta.expiresAt IS NULL OR cta.expiresAt > :now)")
    Optional<CandidateTrackAccess> findActiveByCandidateIdAndTrackId(@Param("candidateId") Long candidateId, @Param("trackId") Long trackId, @Param("now") Instant now);

    @Modifying
    @Transactional
    @Query("UPDATE CandidateTrackAccess cta SET cta.revokedAt = :now WHERE cta.candidate.userId = :candidateId AND cta.track.trackId = :trackId AND cta.revokedAt IS NULL")
    void revokeAccess(@Param("candidateId") Long candidateId, @Param("trackId") Long trackId, @Param("now") Instant now);
}
