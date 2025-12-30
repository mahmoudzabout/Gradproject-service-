package com.competition.repository;

import com.competition.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PostRepository - Data Access Layer for Post entity
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * Find all posts by a specific user (using username)
     */
    @Query("SELECT p FROM Post p WHERE p.user.username = :username ORDER BY p.id DESC")
    List<Post> findByUsernameOrderByIdDesc(@Param("username") String username);

    /**
     * Find posts filtered by a specific track
     */
    @Query("SELECT p FROM Post p JOIN p.tracks t WHERE t.id = :trackId ORDER BY p.id DESC")
    List<Post> findByTrackId(@Param("trackId") Long trackId);

    /**
     * Find posts linked to a specific competition
     */
    List<Post> findByCompetitionIdOrderByIdDesc(Long competitionId);

    /**
     * Find posts by content (case-insensitive partial match)
     */
    List<Post> findByContentContainingIgnoreCase(String content);

    /**
     * Get posts ordered by engagement (likes - dislikes)
     */
    @Query("SELECT p FROM Post p ORDER BY (p.likesCount - p.dislikesCount) DESC")
    List<Post> findAllByEngagement();

    /**
     * Get posts by track ordered by engagement
     */
    @Query("SELECT p FROM Post p JOIN p.tracks t " +
           "WHERE t.id = :trackId " +
           "ORDER BY (p.likesCount - p.dislikesCount) DESC")
    List<Post> findByTrackIdOrderByEngagement(@Param("trackId") Long trackId);

    /**
     * Count posts by user
     */
    @Query("SELECT COUNT(p) FROM Post p WHERE p.user.username = :username")
    long countByUsername(@Param("username") String username);

    /**
     * Get recent posts (all posts ordered by ID descending)
     */
    List<Post> findAllByOrderByIdDesc();

    /**
     * Find posts from users that a specific user follows (feed)
     */
    @Query("SELECT p FROM Post p " +
           "WHERE p.user.username IN (SELECT f.username FROM User u JOIN u.following f WHERE u.username = :username) " +
           "ORDER BY p.id DESC")
    List<Post> findFeedForUser(@Param("username") String username);
}
