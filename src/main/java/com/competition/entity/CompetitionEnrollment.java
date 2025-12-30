package com.competition.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * CompetitionEnrollment Entity - Tracks user participation in competitions
 * 
 * This is a join table entity that connects Users and Competitions.
 * It also stores the user's score and when they finished the competition.
 * Uses a composite key (user_id + competition_id).
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "competition_enrollments")
@IdClass(CompetitionEnrollmentId.class)
public class CompetitionEnrollment {

    /**
     * The user who enrolled in the competition
     * Part of the composite primary key
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * The competition the user enrolled in
     * Part of the composite primary key
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id")
    private Competition competition;

    /**
     * User's total score in this competition
     * Calculated after submission based on correct answers
     */
    @Column(name = "total_score")
    private Float totalScore;

    /**
     * Timestamp when the user finished/submitted the competition
     * Null if not yet completed
     */
    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    // Default constructor required by JPA
    public CompetitionEnrollment() {}

    // Constructor with essential fields
    public CompetitionEnrollment(User user, Competition competition) {
        this.user = user;
        this.competition = competition;
    }

    // Getters and Setters

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Competition getCompetition() {
        return competition;
    }

    public void setCompetition(Competition competition) {
        this.competition = competition;
    }

    public Float getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Float totalScore) {
        this.totalScore = totalScore;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    /**
     * Check if the user has completed/submitted this competition
     * @return true if finishedAt is not null
     */
    public boolean isCompleted() {
        return finishedAt != null;
    }
}
