package com.competition.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Competition Entity - Represents a scheduled quiz/competition
 * 
 * Competitions are timed MCQ quizzes that belong to a specific track.
 * They have a defined start and end time window during which users
 * can participate and answer questions.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "competitions")
public class Competition {

    /**
     * Primary key - Auto-generated unique identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The track this competition belongs to
     * Many competitions can belong to one track
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    /**
     * Name/title of the competition
     */
    @Column(nullable = false)
    private String name;

    /**
     * Detailed description of the competition
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * When the competition starts - users can begin answering questions
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * When the competition ends - no more submissions accepted
     */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /**
     * User enrollments for this competition
     * Tracks who has entered and their scores
     */
    @OneToMany(mappedBy = "competition", cascade = CascadeType.ALL)
    private Set<CompetitionEnrollment> enrollments = new HashSet<>();

    /**
     * Questions in this competition
     */
    @OneToMany(mappedBy = "competition", cascade = CascadeType.ALL)
    private Set<Question> questions = new HashSet<>();

    /**
     * Posts that reference this competition (optional)
     */
    @OneToMany(mappedBy = "competition")
    private Set<Post> posts = new HashSet<>();

    // Default constructor required by JPA
    public Competition() {}

    // Constructor with essential fields
    public Competition(Track track, String name, String description, 
                       LocalDateTime startTime, LocalDateTime endTime) {
        this.track = track;
        this.name = name;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Set<CompetitionEnrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(Set<CompetitionEnrollment> enrollments) {
        this.enrollments = enrollments;
    }

    public Set<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(Set<Question> questions) {
        this.questions = questions;
    }

    public Set<Post> getPosts() {
        return posts;
    }

    public void setPosts(Set<Post> posts) {
        this.posts = posts;
    }

    /**
     * Check if the competition is currently active
     * @return true if current time is within start and end time
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    /**
     * Check if the competition is upcoming (hasn't started yet)
     * @return true if start time is in the future
     */
    public boolean isUpcoming() {
        return LocalDateTime.now().isBefore(startTime);
    }

    /**
     * Check if the competition has ended
     * @return true if end time has passed
     */
    public boolean hasEnded() {
        return LocalDateTime.now().isAfter(endTime);
    }
}
