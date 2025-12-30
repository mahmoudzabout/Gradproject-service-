package com.competition.repository;

import com.competition.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QuestionRepository - Data Access Layer for Question entity
 * 
 * Manages MCQ questions within competitions.
 * Provides queries for fetching questions with their options.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Find all questions for a competition
     * @param competitionId The competition ID
     * @return List of questions in the competition
     */
    List<Question> findByCompetitionId(Long competitionId);

    /**
     * Find all questions for a competition with options eagerly loaded
     * @param competitionId The competition ID
     * @return List of questions with their options
     */
    @Query("SELECT DISTINCT q FROM Question q " +
           "LEFT JOIN FETCH q.options " +
           "WHERE q.competition.id = :competitionId")
    List<Question> findByCompetitionIdWithOptions(@Param("competitionId") Long competitionId);

    /**
     * Count total questions in a competition
     * @param competitionId The competition ID
     * @return Number of questions
     */
    long countByCompetitionId(Long competitionId);

    /**
     * Calculate total possible points for a competition
     * @param competitionId The competition ID
     * @return Sum of all question point weights
     */
    @Query("SELECT COALESCE(SUM(q.pointsWeight), 0) FROM Question q " +
           "WHERE q.competition.id = :competitionId")
    Integer getTotalPointsForCompetition(@Param("competitionId") Long competitionId);

    /**
     * Find questions by text content (for searching)
     * @param text Text to search for
     * @return List of matching questions
     */
    List<Question> findByQuestionTextContainingIgnoreCase(String text);
}
