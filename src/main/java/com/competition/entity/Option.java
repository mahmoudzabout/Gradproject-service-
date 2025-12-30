package com.competition.entity;

import jakarta.persistence.*;

/**
 * Option Entity - Represents an answer option for a multiple choice question
 * 
 * Each option belongs to a specific question and can be marked as
 * the correct answer. Users select one option when answering a question.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "options")
public class Option {

    /**
     * Primary key - Auto-generated unique identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The question this option belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    /**
     * The text content of this option/choice
     */
    @Column(name = "option_text", columnDefinition = "TEXT", nullable = false)
    private String optionText;

    /**
     * Flag indicating if this is the correct answer
     * Only one option per question should be marked as correct
     */
    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect = false;

    // Default constructor required by JPA
    public Option() {}

    // Constructor with essential fields
    public Option(Question question, String optionText, Boolean isCorrect) {
        this.question = question;
        this.optionText = optionText;
        this.isCorrect = isCorrect;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public String getOptionText() {
        return optionText;
    }

    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    /**
     * Convenience method to check if this option is the correct answer
     * @return true if this is the correct option, false otherwise
     */
    public boolean isCorrect() {
        return isCorrect != null && isCorrect;
    }
}
