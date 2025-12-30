package com.competition.repository;

import com.competition.entity.Competition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CompetitionRepository - Data Access Layer for Competition entity
 * 
 * Uses username (String) as the user identifier in queries.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface CompetitionRepository extends JpaRepository<Competition, Long> {

    /**
     * Find competitions by track
     */
    List<Competition> findByTrackId(Long trackId);

    /**
     * Find upcoming competitions for a specific track
     */
    @Query("SELECT c FROM Competition c WHERE c.track.id = :trackId AND c.startTime > :now ORDER BY c.startTime ASC")
    List<Competition> findUpcomingByTrack(@Param("trackId") Long trackId, @Param("now") LocalDateTime now);

    /**
     * Find active competitions (currently running)
     */
    @Query("SELECT c FROM Competition c WHERE c.startTime <= :now AND c.endTime > :now")
    List<Competition> findActiveCompetitions(@Param("now") LocalDateTime now);

    /**
     * Find competitions attempted by a user (completed with a score)
     */
    @Query("SELECT c FROM Competition c JOIN CompetitionEnrollment ce ON c.id = ce.competition.id " +
           "WHERE ce.user.username = :username AND ce.finishedAt IS NOT NULL")
    List<Competition> findAttemptedByUsername(@Param("username") String username);

    /**
     * Find upcoming competitions in tracks that user has attempted
     */
    @Query("SELECT c FROM Competition c where c.startTime > :now order by c.startTime ASC")
    List<Competition> findUpcomingInUserAttemptedTracks(@Param("now") LocalDateTime now);

    /**
     * Find upcoming competitions in tracks that a specific user has attempted
     * This query properly filters by the user's enrolled tracks
     */
    @Query("SELECT DISTINCT c FROM Competition c " +
           "WHERE c.track.id IN (SELECT DISTINCT comp.track.id FROM Competition comp " +
           "JOIN CompetitionEnrollment ce ON comp.id = ce.competition.id " +
           "WHERE ce.user.username = :username AND ce.finishedAt IS NOT NULL) " +
           "AND c.startTime > :now ORDER BY c.startTime ASC")
    List<Competition> findUpcomingInUserAttemptedTracksByUsername(@Param("username") String username, @Param("now") LocalDateTime now);

    /**
     * Find the next upcoming competition for a user (in any track they've attempted)
     */
    @Query("SELECT c FROM Competition c " +
           "WHERE c.track.id IN (SELECT DISTINCT comp.track.id FROM Competition comp " +
           "JOIN CompetitionEnrollment ce ON comp.id = ce.competition.id " +
           "WHERE ce.user.username = :username AND ce.finishedAt IS NOT NULL) " +
           "AND c.startTime > :now " +
           "ORDER BY c.startTime ASC")
    List<Competition> findNextUpcomingForUser(@Param("username") String username, @Param("now") LocalDateTime now);

    /**
     * Find upcoming competitions that user has NOT enrolled in yet
     */
    @Query("SELECT c FROM Competition c " +
           "WHERE c.startTime > :now " +
           "AND c.id NOT IN (SELECT ce.competition.id FROM CompetitionEnrollment ce WHERE ce.user.username = :username) " +
           "ORDER BY c.startTime ASC")
    List<Competition> findUpcomingNotEnrolledByUser(@Param("username") String username, @Param("now") LocalDateTime now);

    /**
     * Find by name containing
     */
    List<Competition> findByNameContainingIgnoreCase(String name);

    /**
     * Count competitions in a track
     */
    long countByTrackId(Long trackId);
}
