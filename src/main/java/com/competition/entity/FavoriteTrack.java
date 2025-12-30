package com.competition.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * FavoriteTrack Entity - Represents a user's favorite track
 * 
 * This entity tracks which tracks users have marked as favorites.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "favorite_tracks")
@IdClass(FavoriteTrackId.class)
public class FavoriteTrack {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "username", nullable = false)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;

    // Default constructor
    public FavoriteTrack() {}

    // Constructor
    public FavoriteTrack(User user, Track track) {
        this.user = user;
        this.track = track;
        this.addedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
}
