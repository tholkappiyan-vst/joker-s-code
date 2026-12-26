package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findBySlug(String slug);

    Optional<Company> findByCompanyName(String companyName);

    List<Company> findByStatusOrderByCompanyNameAsc(String status);

    Page<Company> findByStatusOrderByCompanyNameAsc(String status, Pageable pageable);

    @Query("SELECT pc.company FROM ProblemCompany pc WHERE pc.problem.problemId = :problemId")
    List<Company> findByProblemId(@Param("problemId") Long problemId);
}