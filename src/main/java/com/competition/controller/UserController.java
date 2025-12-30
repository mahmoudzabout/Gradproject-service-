package com.competition.controller;

import com.competition.dto.UserDTO;
import com.competition.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UserController - Handles user profile and social endpoints
 * 
 * Uses username (String) as the unique identifier.
 * Endpoint: /users
 * 
 * @author Competition Platform Team
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get user profile by username
     * 
     * GET /users/{username}
     * 
     * @param username The username to look up
     * @return User profile with stats
     */
    @GetMapping("/{username}")
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable String username) {
        UserDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    /**
     * Get followers of a user
     * 
     * GET /users/{username}/followers
     * 
     * @param username The username
     * @return List of followers
     */
    @GetMapping("/{username}/followers")
    public ResponseEntity<List<UserDTO>> getFollowers(@PathVariable String username) {
        List<UserDTO> followers = userService.getFollowers(username);
        return ResponseEntity.ok(followers);
    }

    /**
     * Get users that a user is following
     * 
     * GET /users/{username}/following
     * 
     * @param username The username
     * @return List of users being followed
     */
    @GetMapping("/{username}/following")
    public ResponseEntity<List<UserDTO>> getFollowing(@PathVariable String username) {
        List<UserDTO> following = userService.getFollowing(username);
        return ResponseEntity.ok(following);
    }

    /**
     * Follow a user
     * 
     * POST /users/{username}/follow?follower={followerUsername}
     * 
     * @param username Target username to follow
     * @param followerUsername Username of the user who wants to follow
     * @return Success message
     */
    @PostMapping("/{username}/follow")
    public ResponseEntity<String> followUser(
            @PathVariable String username,
            @RequestParam("follower") String followerUsername) {
        userService.followUser(followerUsername, username);
        return ResponseEntity.ok("Successfully followed " + username);
    }

    /**
     * Unfollow a user
     * 
     * DELETE /users/{username}/follow?follower={followerUsername}
     * 
     * @param username Target username to unfollow
     * @param followerUsername Username of the user who wants to unfollow
     * @return Success message
     */
    @DeleteMapping("/{username}/follow")
    public ResponseEntity<String> unfollowUser(
            @PathVariable String username,
            @RequestParam("follower") String followerUsername) {
        userService.unfollowUser(followerUsername, username);
        return ResponseEntity.ok("Successfully unfollowed " + username);
    }
}
