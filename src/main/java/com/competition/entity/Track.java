package com.competition.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Track Entity - Represents a learning path/category in the platform
 * 
 * Tracks are the main categories that organize competitions and posts.
 * Examples: "Programming", "Mathematics", "Science", etc.
 * Each track can host multiple competitions and categorize multiple posts.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "tracks")
public class Track {

    /**
     * Primary key - Auto-generated unique identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the track (e.g., "Programming", "Science")
     */
    @Column(nullable = false)
    private String name;



    /**
     * Detailed description of what this track covers
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Background color for the track (hex code e.g., #FF5733)
     */
    @Column(length = 7)
    private String backgroundColor;

    /**
     * Competitions hosted under this track
     * One track can have many competitions
     */
    @OneToMany(mappedBy = "track", cascade = CascadeType.ALL)
    private Set<Competition> competitions = new HashSet<>();

    /**
     * Posts categorized under this track
     * Many-to-Many relationship with Post through PostTrack
     */
    @ManyToMany(mappedBy = "tracks")
    private Set<Post> posts = new HashSet<>();

    // Default constructor required by JPA
    public Track() {}

    // Constructor with essential fields
    public Track(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Constructor with color
    public Track(String name, String description, String backgroundColor) {
        this.name = name;
        this.description = description;
        this.backgroundColor = backgroundColor;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public Set<Competition> getCompetitions() {
        return competitions;
    }

    public void setCompetitions(Set<Competition> competitions) {
        this.competitions = competitions;
    }

    public Set<Post> getPosts() {
        return posts;
    }

    public void setPosts(Set<Post> posts) {
        this.posts = posts;
    }
}
