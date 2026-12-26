package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.CollegeMembership;
import com.sodak.platform.domain.entity.CollegeMembershipId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollegeMembershipRepository extends JpaRepository<CollegeMembership, CollegeMembershipId> {

    List<CollegeMembership> findByUserId(Long userId);

    List<CollegeMembership> findByCollegeId(Long collegeId);
}