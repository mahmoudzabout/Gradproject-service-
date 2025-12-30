package com.competition.repository;

import com.competition.entity.CompetitionEnrollment;
import com.competition.entity.CompetitionEnrollmentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CompetitionEnrollmentRepository - Data Access Layer for CompetitionEnrollment
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface CompetitionEnrollmentRepository extends JpaRepository<CompetitionEnrollment, CompetitionEnrollmentId> {

    /**
     * Find enrollment by username and competition ID
     */
    @Query("SELECT ce FROM CompetitionEnrollment ce WHERE ce.user.username = :username AND ce.competition.id = :competitionId")
    Optional<CompetitionEnrollment> findByUsernameAndCompetitionId(@Param("username") String username, 
                                                                    @Param("competitionId") Long competitionId);

    /**
     * Check if user is enrolled in a competition
     */
    @Query("SELECT COUNT(ce) > 0 FROM CompetitionEnrollment ce WHERE ce.user.username = :username AND ce.competition.id = :competitionId")
    boolean existsByUsernameAndCompetitionId(@Param("username") String username, 
                                              @Param("competitionId") Long competitionId);

    /**
     * Find all enrollments for a user
     */
    @Query("SELECT ce FROM CompetitionEnrollment ce WHERE ce.user.username = :username")
    List<CompetitionEnrollment> findByUsername(@Param("username") String username);

    /**
     * Find all enrollments for a competition
     */
    List<CompetitionEnrollment> findByCompetitionId(Long competitionId);

    /**
     * Count completed competitions for a user
     */
    @Query("SELECT COUNT(ce) FROM CompetitionEnrollment ce WHERE ce.user.username = :username AND ce.finishedAt IS NOT NULL")
    long countCompletedByUsername(@Param("username") String username);

    /**
     * Get total score for a user across all competitions
     */
    @Query("SELECT SUM(ce.totalScore) FROM CompetitionEnrollment ce WHERE ce.user.username = :username AND ce.finishedAt IS NOT NULL")
    Float getTotalScoreForUser(@Param("username") String username);

    /**
     * Get top scorers for a competition
     */
    @Query("SELECT ce FROM CompetitionEnrollment ce WHERE ce.competition.id = :competitionId AND ce.finishedAt IS NOT NULL ORDER BY ce.totalScore DESC")
    List<CompetitionEnrollment> findTopScorers(@Param("competitionId") Long competitionId);
}
