package com.competition.repository;

import com.competition.entity.PostReaction;
import com.competition.entity.PostReactionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * PostReactionRepository - Data Access Layer for PostReaction entity
 * 
 * @author Competition Platform Team
 */
@Repository
public interface PostReactionRepository extends JpaRepository<PostReaction, PostReactionId> {

    /**
     * Find reaction by username and post ID
     */
    @Query("SELECT pr FROM PostReaction pr WHERE pr.user.username = :username AND pr.post.id = :postId")
    Optional<PostReaction> findByUsernameAndPostId(@Param("username") String username, @Param("postId") Long postId);

    /**
     * Check if user has reacted to a post
     */
    @Query("SELECT COUNT(pr) > 0 FROM PostReaction pr WHERE pr.user.username = :username AND pr.post.id = :postId")
    boolean existsByUsernameAndPostId(@Param("username") String username, @Param("postId") Long postId);

    /**
     * Count likes for a post
     */
    @Query("SELECT COUNT(pr) FROM PostReaction pr WHERE pr.post.id = :postId AND pr.reactionType = 'LIKE'")
    long countLikesByPostId(@Param("postId") Long postId);

    /**
     * Count dislikes for a post
     */
    @Query("SELECT COUNT(pr) FROM PostReaction pr WHERE pr.post.id = :postId AND pr.reactionType = 'DISLIKE'")
    long countDislikesByPostId(@Param("postId") Long postId);

    /**
     * Get user's reaction type for a post
     */
    @Query("SELECT pr.reactionType FROM PostReaction pr WHERE pr.user.username = :username AND pr.post.id = :postId")
    Optional<PostReaction.ReactionType> getUserReactionType(@Param("username") String username, @Param("postId") Long postId);
}
