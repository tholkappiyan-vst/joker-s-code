package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.College;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollegeRepository extends JpaRepository<College, Long> {

    Optional<College> findByDomain(String domain);

    Page<College> findByStatusOrderByCollegeNameAsc(String status, Pageable pageable);
}