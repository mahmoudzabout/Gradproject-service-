package com.competition.entity;

import jakarta.persistence.*;

/**
 * UserAnswer Entity - Stores a user's answer to a specific question
 * 
 * This entity tracks which option a user selected when answering
 * a question in a competition. It's used to calculate scores
 * and track user performance.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "user_answers")
public class UserAnswer {

    /**
     * Primary key - Auto-generated unique identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user who submitted this answer
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * The question being answered
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    /**
     * The option the user selected as their answer
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id", nullable = false)
    private Option selectedOption;

    // Default constructor required by JPA
    public UserAnswer() {}

    // Constructor with essential fields
    public UserAnswer(User user, Question question, Option selectedOption) {
        this.user = user;
        this.question = question;
        this.selectedOption = selectedOption;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Option getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(Option selectedOption) {
        this.selectedOption = selectedOption;
    }

    /**
     * Check if the selected option is the correct answer
     * @return true if the selected option is marked as correct
     */
    public boolean isCorrect() {
        return selectedOption != null && selectedOption.getIsCorrect();
    }

    /**
     * Get points earned for this answer
     * @return points if correct, 0 if wrong
     */
    public int getPointsEarned() {
        if (isCorrect() && question != null) {
            return question.getPointsWeight();
        }
        return 0;
    }
}
