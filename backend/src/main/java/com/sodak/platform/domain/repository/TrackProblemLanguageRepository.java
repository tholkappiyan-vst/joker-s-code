package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TrackProblemLanguage;
import com.sodak.platform.domain.entity.TrackProblemLanguageId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TrackProblemLanguageRepository extends JpaRepository<TrackProblemLanguage, TrackProblemLanguageId> {

    @Modifying
    @Query("DELETE FROM TrackProblemLanguage tpl WHERE tpl.trackProblem.track.trackId = :trackId AND tpl.trackProblem.problem.problemId = :problemId")
    void deleteByTrackProblemId(@Param("trackId") Long trackId, @Param("problemId") Long problemId);

    @Modifying
    @Query("DELETE FROM TrackProblemLanguage tpl WHERE tpl.trackProblem.track.trackId = :trackId")
    void deleteByTrackProblemsTrackId(@Param("trackId") Long trackId);
}
