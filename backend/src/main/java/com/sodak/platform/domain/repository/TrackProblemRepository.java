package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TrackProblem;
import com.sodak.platform.domain.entity.TrackProblemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackProblemRepository extends JpaRepository<TrackProblem, TrackProblemId> {

    @Query("SELECT tp FROM TrackProblem tp WHERE tp.track.trackId = :trackId ORDER BY tp.orderIndex ASC")
    List<TrackProblem> findByTrackIdOrderByOrderIndexAsc(@Param("trackId") Long trackId);

    @Query("SELECT tp FROM TrackProblem tp WHERE tp.track.trackId = :trackId AND tp.problem.problemId = :problemId")
    Optional<TrackProblem> findByTrackIdAndProblemId(@Param("trackId") Long trackId, @Param("problemId") Long problemId);

    @Query("SELECT CASE WHEN COUNT(tp) > 0 THEN true ELSE false END FROM TrackProblem tp WHERE tp.track.trackId = :trackId AND tp.problem.problemId = :problemId")
    boolean existsByTrackIdAndProblemId(@Param("trackId") Long trackId, @Param("problemId") Long problemId);

    @Query("SELECT CASE WHEN COUNT(tp) > 0 THEN true ELSE false END FROM TrackProblem tp WHERE tp.track.trackId = :trackId AND tp.orderIndex = :orderIndex")
    boolean existsByTrackIdAndOrderIndex(@Param("trackId") Long trackId, @Param("orderIndex") Integer orderIndex);

    @Query("SELECT COUNT(tp) FROM TrackProblem tp WHERE tp.track.trackId = :trackId")
    long countByTrackId(@Param("trackId") Long trackId);

    @Modifying
    @Transactional
    @Query("DELETE FROM TrackProblem tp WHERE tp.track.trackId = :trackId")
    void deleteByTrackId(@Param("trackId") Long trackId);

    @Query("SELECT tp FROM TrackProblem tp WHERE tp.track.trackId = :trackId AND tp.problem.slug = :slug")
    Optional<TrackProblem> findByTrackIdAndProblemSlug(@Param("trackId") Long trackId, @Param("slug") String slug);
}
