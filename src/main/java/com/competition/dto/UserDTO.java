package com.competition.dto;

import java.util.List;

/**
 * UserDTO - Data Transfer Object for User information
 * 
 * Uses username (String) as the unique identifier.
 * 
 * @author Competition Platform Team
 */
public class UserDTO {

    private String username;  // Primary identifier (unique)
    private String name;
    private String bio;
    private int followerCount;
    private int followingCount;
    private float totalScore;
    private long competitionsCompleted;
    private long tracksAttempted;
    private long favoriteTracksCount;
    
    // Detailed profile info
    private List<CompletedCompetitionInfo> completedCompetitions;
    private List<TrackInfo> attemptedTracks;
    private List<TrackInfo> favoriteTracks;

    // Inner class for completed competition info
    public static class CompletedCompetitionInfo {
        private Long competitionId;
        private String competitionName;
        private String trackName;
        private Float score;
        private Double percentage;
        private String completedAt;

        public CompletedCompetitionInfo() {}

        public CompletedCompetitionInfo(Long competitionId, String competitionName, String trackName, 
                                        Float score, Double percentage, String completedAt) {
            this.competitionId = competitionId;
            this.competitionName = competitionName;
            this.trackName = trackName;
            this.score = score;
            this.percentage = percentage;
            this.completedAt = completedAt;
        }

        // Getters and Setters
        public Long getCompetitionId() { return competitionId; }
        public void setCompetitionId(Long competitionId) { this.competitionId = competitionId; }
        public String getCompetitionName() { return competitionName; }
        public void setCompetitionName(String competitionName) { this.competitionName = competitionName; }
        public String getTrackName() { return trackName; }
        public void setTrackName(String trackName) { this.trackName = trackName; }
        public Float getScore() { return score; }
        public void setScore(Float score) { this.score = score; }
        public Double getPercentage() { return percentage; }
        public void setPercentage(Double percentage) { this.percentage = percentage; }
        public String getCompletedAt() { return completedAt; }
        public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }
    }

    // Inner class for track info
    public static class TrackInfo {
        private Long trackId;
        private String trackName;
        private String backgroundColor;
        private int competitionsCompleted;

        public TrackInfo() {}

        public TrackInfo(Long trackId, String trackName, String backgroundColor, int competitionsCompleted) {
            this.trackId = trackId;
            this.trackName = trackName;
            this.backgroundColor = backgroundColor;
            this.competitionsCompleted = competitionsCompleted;
        }

        // Getters and Setters
        public Long getTrackId() { return trackId; }
        public void setTrackId(Long trackId) { this.trackId = trackId; }
        public String getTrackName() { return trackName; }
        public void setTrackName(String trackName) { this.trackName = trackName; }
        public String getBackgroundColor() { return backgroundColor; }
        public void setBackgroundColor(String backgroundColor) { this.backgroundColor = backgroundColor; }
        public int getCompetitionsCompleted() { return competitionsCompleted; }
        public void setCompetitionsCompleted(int competitionsCompleted) { this.competitionsCompleted = competitionsCompleted; }
    }

    // Constructors

    public UserDTO() {}

    public UserDTO(String username, String name, String bio) {
        this.username = username;
        this.name = name;
        this.bio = bio;
    }

    // Getters and Setters

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public int getFollowerCount() {
        return followerCount;
    }

    public void setFollowerCount(int followerCount) {
        this.followerCount = followerCount;
    }

    public int getFollowingCount() {
        return followingCount;
    }

    public void setFollowingCount(int followingCount) {
        this.followingCount = followingCount;
    }

    public float getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(float totalScore) {
        this.totalScore = totalScore;
    }

    public long getCompetitionsCompleted() {
        return competitionsCompleted;
    }

    public void setCompetitionsCompleted(long competitionsCompleted) {
        this.competitionsCompleted = competitionsCompleted;
    }

    public long getTracksAttempted() {
        return tracksAttempted;
    }

    public void setTracksAttempted(long tracksAttempted) {
        this.tracksAttempted = tracksAttempted;
    }

    public long getFavoriteTracksCount() {
        return favoriteTracksCount;
    }

    public void setFavoriteTracksCount(long favoriteTracksCount) {
        this.favoriteTracksCount = favoriteTracksCount;
    }

    public List<CompletedCompetitionInfo> getCompletedCompetitions() {
        return completedCompetitions;
    }

    public void setCompletedCompetitions(List<CompletedCompetitionInfo> completedCompetitions) {
        this.completedCompetitions = completedCompetitions;
    }

    public List<TrackInfo> getAttemptedTracks() {
        return attemptedTracks;
    }

    public void setAttemptedTracks(List<TrackInfo> attemptedTracks) {
        this.attemptedTracks = attemptedTracks;
    }

    public List<TrackInfo> getFavoriteTracks() {
        return favoriteTracks;
    }

    public void setFavoriteTracks(List<TrackInfo> favoriteTracks) {
        this.favoriteTracks = favoriteTracks;
    }
}
