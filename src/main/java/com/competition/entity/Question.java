package com.competition.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Question Entity - Represents a multiple choice question in a competition
 * 
 * Each question belongs to a specific competition and has multiple options.
 * Questions have a point weight that determines how much they contribute
 * to the total score when answered correctly.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "questions")
public class Question {

    /**
     * Primary key - Auto-generated unique identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The competition this question belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id", nullable = false)
    private Competition competition;

    /**
     * The actual question text
     */
    @Column(name = "question_text", columnDefinition = "TEXT", nullable = false)
    private String questionText;

    /**
     * Points awarded for correct answer
     * Higher weight = more important question
     */
    @Column(name = "points_weight", nullable = false)
    private Integer pointsWeight;

    /**
     * Available options/choices for this question
     */
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Option> options = new HashSet<>();

    /**
     * User answers submitted for this question
     */
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private Set<UserAnswer> userAnswers = new HashSet<>();

    // Default constructor required by JPA
    public Question() {}

    // Constructor with essential fields
    public Question(Competition competition, String questionText, Integer pointsWeight) {
        this.competition = competition;
        this.questionText = questionText;
        this.pointsWeight = pointsWeight;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Competition getCompetition() {
        return competition;
    }

    public void setCompetition(Competition competition) {
        this.competition = competition;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Integer getPointsWeight() {
        return pointsWeight;
    }

    public void setPointsWeight(Integer pointsWeight) {
        this.pointsWeight = pointsWeight;
    }

    public Set<Option> getOptions() {
        return options;
    }

    public void setOptions(Set<Option> options) {
        this.options = options;
    }

    public Set<UserAnswer> getUserAnswers() {
        return userAnswers;
    }

    public void setUserAnswers(Set<UserAnswer> userAnswers) {
        this.userAnswers = userAnswers;
    }

    /**
     * Helper method to add an option to this question
     * @param option The option to add
     */
    public void addOption(Option option) {
        options.add(option);
        option.setQuestion(this);
    }

    /**
     * Helper method to remove an option from this question
     * @param option The option to remove
     */
    public void removeOption(Option option) {
        options.remove(option);
        option.setQuestion(null);
    }

    /**
     * Get the correct option for this question
     * @return The option marked as correct, or null if none found
     */
    public Option getCorrectOption() {
        return options.stream()
                .filter(Option::getIsCorrect)
                .findFirst()
                .orElse(null);
    }
}
