package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Problem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long>, JpaSpecificationExecutor<Problem> {

    Optional<Problem> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("SELECT p FROM Problem p WHERE p.author.userId = :authorId")
    List<Problem> findByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT p FROM Problem p WHERE p.author.userId = :authorId")
    Page<Problem> findByAuthorId(@Param("authorId") Long authorId, Pageable pageable);

    @Query("""
            SELECT p FROM Problem p
            WHERE p.status = 'PUBLISHED'
            AND (p.visibility = 'PUBLIC' OR p.visibility = 'RESTRICTED')
            AND (:difficulty IS NULL OR p.difficulty = :difficulty)
            AND (:tagId IS NULL OR EXISTS (SELECT t FROM Tag t WHERE t MEMBER OF p.tags AND t.tagId = :tagId))
            AND (:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY p.createdAt DESC
            """)
    Page<Problem> findPublishedProblems(
            @Param("difficulty") Problem.Difficulty difficulty,
            @Param("tagId") Long tagId,
            @Param("search") String search,
            Pageable pageable);

    @Query("""
            SELECT p FROM Problem p
            WHERE p.status = 'PUBLISHED'
            AND p.visibility = 'PUBLIC'
            ORDER BY p.createdAt DESC
            """)
    Page<Problem> findPublicProblems(Pageable pageable);

    @Query("""
            SELECT pc.problem FROM ProblemCompany pc
            WHERE pc.company.slug = :companySlug
            AND pc.problem.status = 'PUBLISHED'
            AND (pc.problem.visibility = 'PUBLIC' OR pc.problem.visibility = 'RESTRICTED')
            ORDER BY pc.askedYear DESC
            """)
    Page<Problem> findByCompanySlug(@Param("companySlug") String companySlug, Pageable pageable);

    Page<Problem> findByProblemIdIn(List<Long> problemIds, Pageable pageable);
}
