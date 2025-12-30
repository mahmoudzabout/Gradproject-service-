package com.competition.controller;

import com.competition.dto.PostDTO;
import com.competition.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PostController - Handles post/content and feed endpoints
 * 
 * Uses username (String) as the user identifier.
 * Endpoint: /posts
 * 
 * @author Competition Platform Team
 */
@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    @Autowired
    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * Get posts, optionally filtered by track or user
     * 
     * GET /posts
     * GET /posts?track_id={id}
     * GET /posts?username={username}
     * 
     * @param trackId Optional track ID to filter posts
     * @param username Optional username to filter posts
     * @return List of posts
     */
    @GetMapping
    public ResponseEntity<List<PostDTO>> getPosts(
            @RequestParam(name = "track_id", required = false) Long trackId,
            @RequestParam(name = "username", required = false) String username) {
        
        List<PostDTO> posts;
        if (username != null) {
            // Filter posts by user
            posts = postService.getPostsByUser(username);
        } else if (trackId != null) {
            // Filter posts by track
            posts = postService.getPostsByTrack(trackId);
        } else {
            // Return all recent posts
            posts = postService.getAllPosts();
        }
        return ResponseEntity.ok(posts);
    }

    /**
     * Get posts by a specific user
     * 
     * GET /posts/user/{username}
     * 
     * @param username Username
     * @return List of user's posts
     */
    @GetMapping("/user/{username}")
    public ResponseEntity<List<PostDTO>> getPostsByUser(@PathVariable String username) {
        List<PostDTO> posts = postService.getPostsByUser(username);
        return ResponseEntity.ok(posts);
    }

    /**
     * Get a specific post by ID
     * 
     * GET /posts/{id}
     * 
     * @param id Post ID
     * @return Post data
     */
    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getPostById(@PathVariable Long id) {
        PostDTO post = postService.getPostById(id);
        return ResponseEntity.ok(post);
    }

    /**
     * Create a new post
     * User can tag one or more track_ids and optionally link to a competition_id
     * 
     * POST /posts
     * 
     * @param postDTO Post creation data (requires username, content, optional trackIds and competitionId)
     * @return Created post
     */
    @PostMapping
    public ResponseEntity<PostDTO> createPost(@Valid @RequestBody PostDTO postDTO) {
        PostDTO createdPost = postService.createPost(postDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);
    }

    /**
     * Like a post (user-tracked)
     * 
     * POST /posts/{id}/like?username={username}
     * 
     * @param id Post ID
     * @param username Username of the user liking the post
     * @return Updated post with new like count and user's reaction
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<PostDTO> likePost(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        PostDTO post = postService.likePost(id, username);
        return ResponseEntity.ok(post);
    }

    /**
     * Dislike a post (user-tracked)
     * 
     * POST /posts/{id}/dislike?username={username}
     * 
     * @param id Post ID
     * @param username Username of the user disliking the post
     * @return Updated post with new dislike count and user's reaction
     */
    @PostMapping("/{id}/dislike")
    public ResponseEntity<PostDTO> dislikePost(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        PostDTO post = postService.dislikePost(id, username);
        return ResponseEntity.ok(post);
    }

    /**
     * Get user's reaction to a post
     * 
     * GET /posts/{id}/reaction?username={username}
     * 
     * @param id Post ID
     * @param username Username
     * @return User's reaction type ("LIKE", "DISLIKE", or null)
     */
    @GetMapping("/{id}/reaction")
    public ResponseEntity<String> getUserReaction(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        String reaction = postService.getUserReaction(id, username);
        return ResponseEntity.ok(reaction);
    }
}
