package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.CollegeMembership;
import com.sodak.platform.domain.entity.CollegeMembershipId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollegeMembershipRepository extends JpaRepository<CollegeMembership, CollegeMembershipId> {

    @Query("SELECT cm FROM CollegeMembership cm WHERE cm.user.userId = :userId")
    List<CollegeMembership> findByUserId(@Param("userId") Long userId);

    @Query("SELECT cm FROM CollegeMembership cm WHERE cm.college.collegeId = :collegeId")
    List<CollegeMembership> findByCollegeId(@Param("collegeId") Long collegeId);
}
