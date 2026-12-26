package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Track;
import com.sodak.platform.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackRepository extends JpaRepository<Track, Long> {

    Optional<Track> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
            SELECT t FROM Track t
            LEFT JOIN FETCH t.author a
            LEFT JOIN FETCH a.user u
            WHERE t.trackId = :trackId
            """)
    Optional<Track> findByIdWithDetails(@Param("trackId") Long trackId);

    List<Track> findByAuthorUserIdOrderByCreatedAtDesc(Long authorId);

    Page<Track> findByAuthorUserIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    @Query("""
            SELECT t FROM Track t
            LEFT JOIN FETCH t.author a
            LEFT JOIN FETCH a.user u
            WHERE t.author.userId = :authorId
            ORDER BY t.createdAt DESC
            """)
    List<Track> findByAuthorIdWithUser(Long authorId);

    @Query("""
            SELECT t FROM Track t
            LEFT JOIN FETCH t.author a
            LEFT JOIN FETCH a.user u
            WHERE (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(t.slug) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:status IS NULL OR t.status = :status)
            AND (:difficulty IS NULL OR t.difficulty = :difficulty)
            AND (:authorId IS NULL OR t.author.userId = :authorId)
            AND (:isPublic IS NULL OR t.isPublic = :isPublic)
            AND (:currentUserId IS NULL OR t.isPublic = true OR t.author.userId = :currentUserId
                 OR t.status = 'PUBLISHED')
            ORDER BY t.createdAt DESC
            """)
    Page<Track> findWithFilters(
            @Param("search") String search,
            @Param("status") Track.TrackStatus status,
            @Param("difficulty") Track.TrackDifficulty difficulty,
            @Param("authorId") Long authorId,
            @Param("isPublic") Boolean isPublic,
            @Param("currentUserId") Long currentUserId,
            Pageable pageable
    );
}