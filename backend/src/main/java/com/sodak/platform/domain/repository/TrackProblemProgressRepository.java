package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TrackProblemProgress;
import com.sodak.platform.domain.entity.TrackProblemProgressId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackProblemProgressRepository extends JpaRepository<TrackProblemProgress, TrackProblemProgressId> {

    List<TrackProblemProgress> findByEnrollmentId(Long enrollmentId);

    Optional<TrackProblemProgress> findByEnrollmentIdAndProblemId(Long enrollmentId, Long problemId);

    @Query("SELECT tpp FROM TrackProblemProgress tpp WHERE tpp.enrollment.enrollmentId = :enrollmentId AND tpp.trackProblem.id.trackId = :trackId AND tpp.trackProblem.id.problemId = :problemId")
    Optional<TrackProblemProgress> findByEnrollmentIdAndTrackProblemId(
            @Param("enrollmentId") Long enrollmentId,
            @Param("trackId") Long trackId,
            @Param("problemId") Long problemId
    );
}