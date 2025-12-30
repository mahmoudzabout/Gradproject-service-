package com.competition.repository;

import com.competition.entity.Option;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * OptionRepository - Data Access Layer for Option entity
 * 
 * Manages answer options for MCQ questions.
 * 
 * @author Competition Platform Team
 */
@Repository
public interface OptionRepository extends JpaRepository<Option, Long> {

    /**
     * Find all options for a specific question
     * @param questionId The question ID
     * @return List of options
     */
    List<Option> findByQuestionId(Long questionId);

    /**
     * Find the correct option for a question
     * @param questionId The question ID
     * @return Optional containing the correct option if found
     */
    @Query("SELECT o FROM Option o WHERE o.question.id = :questionId AND o.isCorrect = true")
    Optional<Option> findCorrectOptionByQuestionId(@Param("questionId") Long questionId);

    /**
     * Count options for a question
     * @param questionId The question ID
     * @return Number of options
     */
    long countByQuestionId(Long questionId);

    /**
     * Check if an option belongs to a specific question
     * @param optionId The option ID
     * @param questionId The question ID
     * @return true if the option belongs to the question
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM Option o " +
           "WHERE o.id = :optionId AND o.question.id = :questionId")
    boolean belongsToQuestion(@Param("optionId") Long optionId, @Param("questionId") Long questionId);
}
