package com.competition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * PostDTO - Data Transfer Object for Post operations
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
public class PostDTO {

    private Long id;

    @NotNull(message = "Username is required")
    private String username;  // Changed from userId to username

    private String authorName;  // Display name of the author

    @NotBlank(message = "Content is required")
    private String content;

    private Long competitionId;  // Optional: link to a competition
    private String competitionName;  // For display

    private List<Long> trackIds;  // For creating posts
    private List<TrackDTO> tracks;  // For reading posts

    private int likesCount;
    private int dislikesCount;
    private String userReaction;  // Current user's reaction: "LIKE", "DISLIKE", or null

    // Constructors

    public PostDTO() {}

    public PostDTO(Long id, String username, String authorName, String content, 
                   int likesCount, int dislikesCount) {
        this.id = id;
        this.username = username;
        this.authorName = authorName;
        this.content = content;
        this.likesCount = likesCount;
        this.dislikesCount = dislikesCount;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getCompetitionId() {
        return competitionId;
    }

    public void setCompetitionId(Long competitionId) {
        this.competitionId = competitionId;
    }

    public String getCompetitionName() {
        return competitionName;
    }

    public void setCompetitionName(String competitionName) {
        this.competitionName = competitionName;
    }

    public List<Long> getTrackIds() {
        return trackIds;
    }

    public void setTrackIds(List<Long> trackIds) {
        this.trackIds = trackIds;
    }

    public List<TrackDTO> getTracks() {
        return tracks;
    }

    public void setTracks(List<TrackDTO> tracks) {
        this.tracks = tracks;
    }

    public int getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(int likesCount) {
        this.likesCount = likesCount;
    }

    public int getDislikesCount() {
        return dislikesCount;
    }

    public void setDislikesCount(int dislikesCount) {
        this.dislikesCount = dislikesCount;
    }

    public String getUserReaction() {
        return userReaction;
    }

    public void setUserReaction(String userReaction) {
        this.userReaction = userReaction;
    }
}
