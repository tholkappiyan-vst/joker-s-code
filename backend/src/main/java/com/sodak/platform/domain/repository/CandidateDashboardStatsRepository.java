package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.CandidateDashboardStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateDashboardStatsRepository extends JpaRepository<CandidateDashboardStats, Long> {

    Optional<CandidateDashboardStats> findByCandidateId(Long candidateId);
}