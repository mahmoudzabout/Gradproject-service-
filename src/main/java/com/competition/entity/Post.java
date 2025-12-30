package com.competition.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Post Entity - Represents user-created content in the platform
 * 
 * Posts are social content created by users. They can be tagged
 * with one or more tracks and optionally linked to a competition.
 * Posts have like/dislike counts for engagement tracking.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "posts")
public class Post {

    /**
     * Primary key - Auto-generated unique identifier
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user who created this post
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Optional competition this post is linked to
     * Can be null if the post is not competition-related
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id")
    private Competition competition;

    /**
     * The main content/body of the post
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * Number of likes this post has received
     */
    @Column(name = "likes_count", nullable = false)
    private Integer likesCount = 0;

    /**
     * Number of dislikes this post has received
     */
    @Column(name = "dislikes_count", nullable = false)
    private Integer dislikesCount = 0;

    /**
     * Tracks this post is tagged with
     * Many-to-Many relationship with Track
     */
    @ManyToMany
    @JoinTable(
        name = "post_tracks",
        joinColumns = @JoinColumn(name = "post_id"),
        inverseJoinColumns = @JoinColumn(name = "track_id")
    )
    private Set<Track> tracks = new HashSet<>();

    // Default constructor required by JPA
    public Post() {}

    // Constructor with essential fields
    public Post(User user, String content) {
        this.user = user;
        this.content = content;
    }

    // Constructor with all fields
    public Post(User user, Competition competition, String content) {
        this.user = user;
        this.competition = competition;
        this.content = content;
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

    public Competition getCompetition() {
        return competition;
    }

    public void setCompetition(Competition competition) {
        this.competition = competition;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }

    public Integer getDislikesCount() {
        return dislikesCount;
    }

    public void setDislikesCount(Integer dislikesCount) {
        this.dislikesCount = dislikesCount;
    }

    public Set<Track> getTracks() {
        return tracks;
    }

    public void setTracks(Set<Track> tracks) {
        this.tracks = tracks;
    }

    /**
     * Helper method to add a track tag to this post
     * @param track The track to add
     */
    public void addTrack(Track track) {
        this.tracks.add(track);
        track.getPosts().add(this);
    }

    /**
     * Helper method to remove a track tag from this post
     * @param track The track to remove
     */
    public void removeTrack(Track track) {
        this.tracks.remove(track);
        track.getPosts().remove(this);
    }

    /**
     * Increment the like count by 1
     */
    public void like() {
        this.likesCount++;
    }

    /**
     * Increment the dislike count by 1
     */
    public void dislike() {
        this.dislikesCount++;
    }

    /**
     * Calculate the engagement score (likes - dislikes)
     * @return The net engagement score
     */
    public int getEngagementScore() {
        return likesCount - dislikesCount;
    }
}
