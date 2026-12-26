package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Track;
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

    @Query("""
            SELECT t FROM Track t
            LEFT JOIN FETCH t.author a
            LEFT JOIN FETCH a.candidateProfile
            LEFT JOIN FETCH a.authorProfile
            WHERE t.trackId = :trackId
            """)
    Optional<Track> findByIdWithDetails(@Param("trackId") Long trackId);

    List<Track> findByAuthorUserIdOrderByCreatedAtDesc(Long authorId);

    Page<Track> findByAuthorUserIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    @Query("""
            SELECT t FROM Track t
            LEFT JOIN FETCH t.author a
            LEFT JOIN FETCH a.candidateProfile
            LEFT JOIN FETCH a.authorProfile
            WHERE t.author.userId = :authorId
            ORDER BY t.createdAt DESC
            """)
    List<Track> findByAuthorIdWithUser(Long authorId);

    @Query("""
            SELECT t FROM Track t
            LEFT JOIN FETCH t.author a
            LEFT JOIN FETCH a.candidateProfile
            LEFT JOIN FETCH a.authorProfile
            WHERE (:search IS NULL OR LOWER(t.trackName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:status IS NULL OR t.status = :status)
            AND (:visibility IS NULL OR t.visibility = :visibility)
            AND (:authorId IS NULL OR t.author.userId = :authorId)
            AND (:currentUserId IS NULL OR t.visibility = com.sodak.platform.domain.entity.Track.Visibility.PUBLIC
                 OR t.author.userId = :currentUserId
                 OR t.status = com.sodak.platform.domain.entity.Track.TrackStatus.PUBLISHED)
            ORDER BY t.createdAt DESC
            """)
    Page<Track> findWithFilters(
            @Param("search") String search,
            @Param("status") Track.TrackStatus status,
            @Param("visibility") Track.Visibility visibility,
            @Param("authorId") Long authorId,
            @Param("currentUserId") Long currentUserId,
            Pageable pageable
    );
}
