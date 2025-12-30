package com.competition.service;

import com.competition.dto.RegisterRequest;
import com.competition.dto.UserDTO;
import com.competition.entity.CompetitionEnrollment;
import com.competition.entity.Track;
import com.competition.entity.User;
import com.competition.repository.CompetitionEnrollmentRepository;
import com.competition.repository.FavoriteTrackRepository;
import com.competition.repository.TrackRepository;
import com.competition.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * UserService - Business Logic Layer for User operations
 * 
 * Uses username (String) as the unique identifier.
 * 
 * @author Competition Platform Team
 */
@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final CompetitionEnrollmentRepository enrollmentRepository;
    private final TrackRepository trackRepository;
    private final FavoriteTrackRepository favoriteTrackRepository;

    @Autowired
    public UserService(UserRepository userRepository, 
                       CompetitionEnrollmentRepository enrollmentRepository,
                       TrackRepository trackRepository,
                       FavoriteTrackRepository favoriteTrackRepository) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.trackRepository = trackRepository;
        this.favoriteTrackRepository = favoriteTrackRepository;
    }

    /**
     * Register a new user
     * @param request Registration data
     * @return Created user as DTO
     */
    public UserDTO registerUser(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists: " + request.getUsername());
        }

        // Create new user (username is the primary key)
        User user = new User(request.getName(), request.getUsername(), request.getBio());
        User savedUser = userRepository.save(user);

        return convertToDTO(savedUser);
    }

    /**
     * Get user profile by username with stats
     * @param username The username to look up
     * @return User DTO with full profile data
     */
    @Transactional(readOnly = true)
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findById(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        return convertToFullDTO(user);
    }

    /**
     * Get followers of a user
     * @param username Username
     * @return List of follower DTOs
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getFollowers(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        List<User> followers = userRepository.findFollowersByUsername(username);
        return followers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get users that a user is following
     * @param username Username
     * @return List of following user DTOs
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getFollowing(String username) {
        // Verify user  exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        List<User> following = userRepository.findFollowingByUsername(username);
        return following.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Follow a user
     * @param followerUsername Username of the user who wants to follow
     * @param targetUsername Username of the user to be followed
     */
    public void followUser(String followerUsername, String targetUsername) {
        if (followerUsername.equals(targetUsername)) {
            throw new RuntimeException("Users cannot follow themselves");
        }

        User follower = userRepository.findById(followerUsername)
                .orElseThrow(() -> new RuntimeException("Follower not found: " + followerUsername));
        
        User target = userRepository.findById(targetUsername)
                .orElseThrow(() -> new RuntimeException("Target user not found: " + targetUsername));

        // Check if already following
        if (follower.getFollowing().contains(target)) {
            throw new RuntimeException("Already following this user");
        }

        follower.follow(target);
        userRepository.save(follower);
    }

    /**
     * Unfollow a user
     * @param followerUsername Username of the user who wants to unfollow
     * @param targetUsername Username of the user to be unfollowed
     */
    public void unfollowUser(String followerUsername, String targetUsername) {
        User follower = userRepository.findById(followerUsername)
                .orElseThrow(() -> new RuntimeException("Follower not found: " + followerUsername));
        
        User target = userRepository.findById(targetUsername)
                .orElseThrow(() -> new RuntimeException("Target user not found: " + targetUsername));

        // Check if actually following
        if (!follower.getFollowing().contains(target)) {
            throw new RuntimeException("Not following this user");
        }

        follower.unfollow(target);
        userRepository.save(follower);
    }

    /**
     * Convert User entity to basic DTO
     */
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getUsername(),
                user.getName(),
                user.getBio()
        );
    }

    /**
     * Convert User entity to full DTO with stats
     */
    private UserDTO convertToFullDTO(User user) {
        int followerCount = userRepository.getFollowerCount(user.getUsername());
        int followingCount = userRepository.getFollowingCount(user.getUsername());
        Float totalScore = enrollmentRepository.getTotalScoreForUser(user.getUsername());
        long competitionsCompleted = enrollmentRepository.countCompletedByUsername(user.getUsername());

        UserDTO dto = new UserDTO(user.getUsername(), user.getName(), user.getBio());
        dto.setFollowerCount(followerCount);
        dto.setFollowingCount(followingCount);
        dto.setTotalScore(totalScore != null ? totalScore : 0f);
        dto.setCompetitionsCompleted(competitionsCompleted);

        // Get completed competitions with details
        List<CompetitionEnrollment> completedEnrollments = enrollmentRepository.findByUsername(user.getUsername())
                .stream()
                .filter(e -> e.getFinishedAt() != null)
                .collect(Collectors.toList());

        List<UserDTO.CompletedCompetitionInfo> completedCompetitionInfos = completedEnrollments.stream()
                .map(enrollment -> {
                    int totalQuestions = enrollment.getCompetition().getQuestions().size();
                    double percentage = totalQuestions > 0 
                            ? (enrollment.getTotalScore() / totalQuestions) * 100 
                            : 0.0;
                    return new UserDTO.CompletedCompetitionInfo(
                            enrollment.getCompetition().getId(),
                            enrollment.getCompetition().getName(),
                            enrollment.getCompetition().getTrack().getName(),
                            enrollment.getTotalScore(),
                            percentage,
                            enrollment.getFinishedAt() != null ? enrollment.getFinishedAt().toString() : null
                    );
                })
                .collect(Collectors.toList());
        dto.setCompletedCompetitions(completedCompetitionInfos);

        // Get tracks attempted with competition counts
        List<Track> attemptedTracks = trackRepository.findTracksAttemptedByUsername(user.getUsername());
        Map<Long, Integer> trackCompetitionCounts = new HashMap<>();
        for (CompetitionEnrollment enrollment : completedEnrollments) {
            Long trackId = enrollment.getCompetition().getTrack().getId();
            trackCompetitionCounts.merge(trackId, 1, Integer::sum);
        }

        List<UserDTO.TrackInfo> attemptedTrackInfos = attemptedTracks.stream()
                .map(track -> new UserDTO.TrackInfo(
                        track.getId(),
                        track.getName(),
                        track.getBackgroundColor(),
                        trackCompetitionCounts.getOrDefault(track.getId(), 0)
                ))
                .collect(Collectors.toList());
        dto.setAttemptedTracks(attemptedTrackInfos);
        dto.setTracksAttempted(attemptedTracks.size());

        // Get favorite tracks
        List<Track> favTracks = favoriteTrackRepository.findTracksByUsername(user.getUsername());
        List<UserDTO.TrackInfo> favoriteTrackInfos = favTracks.stream()
                .map(track -> new UserDTO.TrackInfo(
                        track.getId(),
                        track.getName(),
                        track.getBackgroundColor(),
                        trackCompetitionCounts.getOrDefault(track.getId(), 0)
                ))
                .collect(Collectors.toList());
        dto.setFavoriteTracks(favoriteTrackInfos);
        dto.setFavoriteTracksCount(favTracks.size());

        return dto;
    }
}
