package com.competition.repository;

import com.competition.entity.UserAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UserAnswerRepository - Data Access Layer for UserAnswer entity
 * 
 * Manages user's submitted answers to competition questions.
 * Used for score calculation and tracking user responses.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {

    /**
     * Find all answers submitted by a user for a specific competition
     * @param userId The user ID
     * @param competitionId The competition ID
     * @return List of user's answers
     */
    @Query("SELECT ua FROM UserAnswer ua " +
           "WHERE ua.user.id = :userId AND ua.question.competition.id = :competitionId")
    List<UserAnswer> findByUserIdAndCompetitionId(
            @Param("userId") Long userId, 
            @Param("competitionId") Long competitionId);

    /**
     * Find a user's answer for a specific question
     * @param userId The user ID
     * @param questionId The question ID
     * @return Optional containing the answer if found
     */
    @Query("SELECT ua FROM UserAnswer ua " +
           "WHERE ua.user.id = :userId AND ua.question.id = :questionId")
    Optional<UserAnswer> findByUserIdAndQuestionId(
            @Param("userId") Long userId, 
            @Param("questionId") Long questionId);

    /**
     * Check if user has already answered a question
     * @param userId The user ID
     * @param questionId The question ID
     * @return true if answer exists
     */
    @Query("SELECT CASE WHEN COUNT(ua) > 0 THEN true ELSE false END FROM UserAnswer ua " +
           "WHERE ua.user.id = :userId AND ua.question.id = :questionId")
    boolean existsByUserIdAndQuestionId(
            @Param("userId") Long userId, 
            @Param("questionId") Long questionId);

    /**
     * Count correct answers for a user in a competition
     * @param userId The user ID
     * @param competitionId The competition ID
     * @return Number of correct answers
     */
    @Query("SELECT COUNT(ua) FROM UserAnswer ua " +
           "WHERE ua.user.id = :userId " +
           "AND ua.question.competition.id = :competitionId " +
           "AND ua.selectedOption.isCorrect = true")
    long countCorrectAnswers(
            @Param("userId") Long userId, 
            @Param("competitionId") Long competitionId);

    /**
     * Calculate total score for a user in a competition
     * @param userId The user ID
     * @param competitionId The competition ID
     * @return Total points earned
     */
    @Query("SELECT COALESCE(SUM(ua.question.pointsWeight), 0) FROM UserAnswer ua " +
           "WHERE ua.user.id = :userId " +
           "AND ua.question.competition.id = :competitionId " +
           "AND ua.selectedOption.isCorrect = true")
    Integer calculateScore(
            @Param("userId") Long userId, 
            @Param("competitionId") Long competitionId);

    /**
     * Find all answers for a specific question (for statistics)
     * @param questionId The question ID
     * @return List of all user answers for the question
     */
    List<UserAnswer> findByQuestionId(Long questionId);

    /**
     * Count answers for each option of a question (for statistics)
     * @param questionId The question ID
     * @param optionId The option ID
     * @return Number of users who selected this option
     */
    @Query("SELECT COUNT(ua) FROM UserAnswer ua " +
           "WHERE ua.question.id = :questionId AND ua.selectedOption.id = :optionId")
    long countByQuestionIdAndOptionId(
            @Param("questionId") Long questionId, 
            @Param("optionId") Long optionId);
}
