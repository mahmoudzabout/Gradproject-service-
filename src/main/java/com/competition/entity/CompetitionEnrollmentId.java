package com.competition.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * CompetitionEnrollmentId - Composite Primary Key for CompetitionEnrollment
 * 
 * Combines username (String) and competition ID to form a unique identifier.
 * 
 * @author Competition Platform Team
 */
public class CompetitionEnrollmentId implements Serializable {

    private String user;     // Maps to User's username
    private Long competition; // Maps to Competition's id

    public CompetitionEnrollmentId() {}

    public CompetitionEnrollmentId(String user, Long competition) {
        this.user = user;
        this.competition = competition;
    }

    // Getters and Setters

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Long getCompetition() {
        return competition;
    }

    public void setCompetition(Long competition) {
        this.competition = competition;
    }

    // equals and hashCode are required for composite keys

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompetitionEnrollmentId that = (CompetitionEnrollmentId) o;
        return Objects.equals(user, that.user) && 
               Objects.equals(competition, that.competition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, competition);
    }
}
