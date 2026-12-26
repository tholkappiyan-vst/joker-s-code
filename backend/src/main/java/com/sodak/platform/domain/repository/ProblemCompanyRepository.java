package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ProblemCompany;
import com.sodak.platform.domain.entity.ProblemCompanyId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProblemCompanyRepository extends JpaRepository<ProblemCompany, ProblemCompanyId> {

    @Query("SELECT pc FROM ProblemCompany pc WHERE pc.problem.problemId = :problemId")
    List<ProblemCompany> findByProblemId(@Param("problemId") Long problemId);

    @Query("SELECT pc FROM ProblemCompany pc WHERE pc.company.companyId = :companyId")
    List<ProblemCompany> findByCompanyId(@Param("companyId") Long companyId);
}
