package com.competition.repository;

import com.competition.entity.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * TrackRepository - Data Access Layer for Track entity
 * 
 * Uses username (String) as the user identifier in queries.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface TrackRepository extends JpaRepository<Track, Long> {

    /**
     * Find track by exact name
     */
    Track findByName(String name);

    /**
     * Check if track exists by name
     */
    boolean existsByName(String name);

    /**
     * Find tracks by partial name match
     */
    List<Track> findByNameContainingIgnoreCase(String name);

    /**
     * Find all tracks ordered by name
     */
    List<Track> findAllByOrderByNameAsc();

    /**
     * Find tracks that a user has attempted (participated in at least one competition)
     */
    @Query("SELECT DISTINCT t FROM Track t " +
           "JOIN Competition c ON c.track.id = t.id " +
           "JOIN CompetitionEnrollment ce ON ce.competition.id = c.id " +
           "WHERE ce.user.username = :username AND ce.finishedAt IS NOT NULL")
    List<Track> findTracksAttemptedByUsername(@Param("username") String username);

    /**
     * Find tracks with upcoming competitions
     */
    @Query("SELECT DISTINCT t FROM Track t " +
           "JOIN Competition c ON c.track.id = t.id " +
           "WHERE c.startTime > CURRENT_TIMESTAMP")
    List<Track> findTracksWithUpcomingCompetitions();
}
