package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TrackProblem;
import com.sodak.platform.domain.entity.TrackProblemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackProblemRepository extends JpaRepository<TrackProblem, TrackProblemId> {

    List<TrackProblem> findByTrackIdOrderByOrderIndexAsc(Long trackId);

    Optional<TrackProblem> findByTrackIdAndProblemId(Long trackId, Long problemId);

    boolean existsByTrackIdAndProblemId(Long trackId, Long problemId);

    boolean existsByTrackIdAndOrderIndex(Long trackId, Integer orderIndex);

    @Query("SELECT COUNT(tp) FROM TrackProblem tp WHERE tp.track.trackId = :trackId")
    long countByTrackId(@Param("trackId") Long trackId);

    void deleteByTrackId(Long trackId);

    Optional<TrackProblem> findByTrackIdAndProblemSlug(Long trackId, String slug);
}