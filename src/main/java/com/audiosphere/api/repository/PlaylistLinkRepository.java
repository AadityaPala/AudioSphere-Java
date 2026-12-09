package com.audiosphere.api.repository;

import com.audiosphere.api.dto.RecommendationSeed;
import com.audiosphere.api.model.PlaylistLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PlaylistLinkRepository extends JpaRepository<PlaylistLink, Long> {

    @Transactional(readOnly = true)
    List<PlaylistLink> findByUserId(String userId);

    @Transactional(readOnly = true)
    boolean existsByUserIdAndUrl(String userId, String url);

    /**
     * Fetch only the columns consumed by the recommendation service.
     * In particular, this avoids loading potentially large lyrics fields.
     */
    @Transactional(readOnly = true)
    @Query("""
            select new com.audiosphere.api.dto.RecommendationSeed(
                link.title,
                link.artist,
                link.genre,
                link.releaseYear
            )
            from PlaylistLink link
            where link.userId = :userId
            """)
    List<RecommendationSeed> findRecommendationSeedsByUserId(
            @Param("userId") String userId);

    /**
     * Delete matching rows directly in the database instead of loading each
     * entity and issuing individual delete statements.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query("""
            delete from PlaylistLink link
            where link.userId = :userId
              and link.url = :url
            """)
    int deleteByUserIdAndUrl(
            @Param("userId") String userId,
            @Param("url") String url);
}
