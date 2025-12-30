package com.competition.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * FavoriteTrackId - Composite primary key for FavoriteTrack
 * 
 * @author Competition Platform Team
 */
public class FavoriteTrackId implements Serializable {

    private String user;  // Maps to User.username
    private Long track;   // Maps to Track.id

    // Default constructor
    public FavoriteTrackId() {}

    // Constructor
    public FavoriteTrackId(String user, Long track) {
        this.user = user;
        this.track = track;
    }

    // Getters and Setters

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Long getTrack() {
        return track;
    }

    public void setTrack(Long track) {
        this.track = track;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FavoriteTrackId that = (FavoriteTrackId) o;
        return Objects.equals(user, that.user) && Objects.equals(track, that.track);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, track);
    }
}
