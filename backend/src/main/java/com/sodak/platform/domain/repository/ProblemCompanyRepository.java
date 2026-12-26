package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ProblemCompany;
import com.sodak.platform.domain.entity.ProblemCompanyId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProblemCompanyRepository extends JpaRepository<ProblemCompany, ProblemCompanyId> {

    List<ProblemCompany> findByProblemId(Long problemId);

    List<ProblemCompany> findByCompanyId(Long companyId);
}