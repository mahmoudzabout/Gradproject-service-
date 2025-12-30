package com.competition.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AnswerSubmissionDTO - Data Transfer Object for submitting quiz answers
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
public class AnswerSubmissionDTO {

    @NotNull(message = "Username is required")
    private String username;  // Changed from userId to username

    @NotNull(message = "Answers are required")
    private List<Answer> answers;

    // Response fields (populated after submission)
    private Float totalScore;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private Double percentage;
    private LocalDateTime completedAt;

    // Inner class for individual answers
    public static class Answer {
        private Long questionId;
        private Long selectedOptionId;

        public Answer() {}

        public Answer(Long questionId, Long selectedOptionId) {
            this.questionId = questionId;
            this.selectedOptionId = selectedOptionId;
        }

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public Long getSelectedOptionId() {
            return selectedOptionId;
        }

        public void setSelectedOptionId(Long selectedOptionId) {
            this.selectedOptionId = selectedOptionId;
        }
    }

    // Constructors

    public AnswerSubmissionDTO() {}

    // Getters and Setters

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<Answer> answers) {
        this.answers = answers;
    }

    public Float getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Float totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(Integer correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
