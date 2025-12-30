package com.competition.repository;

import com.competition.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UserRepository - Data Access Layer for User entity
 * 
 * Uses String (username) as the primary key.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find user by username (same as findById since username is the PK)
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Find users by partial name match
     */
    List<User> findByNameContainingIgnoreCase(String name);

    /**
     * Get list of users that follow a specific user
     */
    @Query("SELECT u FROM User u JOIN u.following f WHERE f.username = :username")
    List<User> findFollowersByUsername(@Param("username") String username);

    /**
     * Get list of users that a specific user is following
     */
    @Query("SELECT f FROM User u JOIN u.following f WHERE u.username = :username")
    List<User> findFollowingByUsername(@Param("username") String username);

    /**
     * Count followers for a user
     */
    @Query("SELECT COUNT(u) FROM User u JOIN u.following f WHERE f.username = :username")
    int getFollowerCount(@Param("username") String username);

    /**
     * Count users that a user is following
     */
    @Query("SELECT COUNT(f) FROM User u JOIN u.following f WHERE u.username = :username")
    int getFollowingCount(@Param("username") String username);

    /**
     * Check if one user follows another
     */
    @Query("SELECT COUNT(u) > 0 FROM User u JOIN u.following f " +
           "WHERE u.username = :followerUsername AND f.username = :targetUsername")
    boolean isFollowing(@Param("followerUsername") String followerUsername, 
                       @Param("targetUsername") String targetUsername);
}
