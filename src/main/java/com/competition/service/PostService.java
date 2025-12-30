package com.competition.service;

import com.competition.dto.PostDTO;
import com.competition.dto.TrackDTO;
import com.competition.entity.Competition;
import com.competition.entity.Post;
import com.competition.entity.PostReaction;
import com.competition.entity.Track;
import com.competition.entity.User;
import com.competition.repository.CompetitionRepository;
import com.competition.repository.PostReactionRepository;
import com.competition.repository.PostRepository;
import com.competition.repository.TrackRepository;
import com.competition.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * PostService - Business Logic Layer for Post operations
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
@Service
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TrackRepository trackRepository;
    private final CompetitionRepository competitionRepository;
    private final PostReactionRepository postReactionRepository;

    @Autowired
    public PostService(PostRepository postRepository, 
                       UserRepository userRepository,
                       TrackRepository trackRepository,
                       CompetitionRepository competitionRepository,
                       PostReactionRepository postReactionRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.trackRepository = trackRepository;
        this.competitionRepository = competitionRepository;
        this.postReactionRepository = postReactionRepository;
    }

    /**
     * Get all posts
     */
    @Transactional(readOnly = true)
    public List<PostDTO> getAllPosts() {
        return postRepository.findAllByOrderByIdDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get post by ID
     */
    @Transactional(readOnly = true)
    public PostDTO getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found: " + id));
        return convertToDTO(post);
    }

    /**
     * Get posts by track
     */
    @Transactional(readOnly = true)
    public List<PostDTO> getPostsByTrack(Long trackId) {
        return postRepository.findByTrackId(trackId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get posts by user (using username)
     */
    @Transactional(readOnly = true)
    public List<PostDTO> getPostsByUser(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }
        
        return postRepository.findByUsernameOrderByIdDesc(username).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Create a new post
     */
    public PostDTO createPost(PostDTO postDTO) {
        User user = userRepository.findById(postDTO.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found: " + postDTO.getUsername()));

        Post post = new Post(user, postDTO.getContent());

        // Link to competition if provided
        if (postDTO.getCompetitionId() != null) {
            Competition competition = competitionRepository.findById(postDTO.getCompetitionId())
                    .orElseThrow(() -> new RuntimeException("Competition not found"));
            post.setCompetition(competition);
        }

        // Add tracks
        if (postDTO.getTrackIds() != null && !postDTO.getTrackIds().isEmpty()) {
            for (Long trackId : postDTO.getTrackIds()) {
                Track track = trackRepository.findById(trackId)
                        .orElseThrow(() -> new RuntimeException("Track not found: " + trackId));
                post.addTrack(track);
            }
        }

        Post savedPost = postRepository.save(post);
        return convertToDTO(savedPost);
    }

    /**
     * Like a post (user-tracked)
     */
    public PostDTO likePost(Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found: " + postId));
        User user = userRepository.findById(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // Check if user already reacted
        java.util.Optional<PostReaction> existingReaction = postReactionRepository.findByUsernameAndPostId(username, postId);
        
        if (existingReaction.isPresent()) {
            PostReaction reaction = existingReaction.get();
            if (reaction.getReactionType() == PostReaction.ReactionType.LIKE) {
                // Already liked, remove the like
                postReactionRepository.delete(reaction);
                post.setLikesCount(post.getLikesCount() - 1);
            } else {
                // Was dislike, change to like
                reaction.setReactionType(PostReaction.ReactionType.LIKE);
                postReactionRepository.save(reaction);
                post.setLikesCount(post.getLikesCount() + 1);
                post.setDislikesCount(post.getDislikesCount() - 1);
            }
        } else {
            // New like
            PostReaction reaction = new PostReaction(user, post, PostReaction.ReactionType.LIKE);
            postReactionRepository.save(reaction);
            post.setLikesCount(post.getLikesCount() + 1);
        }
        
        Post savedPost = postRepository.save(post);
        return convertToDTO(savedPost, username);
    }

    /**
     * Dislike a post (user-tracked)
     */
    public PostDTO dislikePost(Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found: " + postId));
        User user = userRepository.findById(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // Check if user already reacted
        java.util.Optional<PostReaction> existingReaction = postReactionRepository.findByUsernameAndPostId(username, postId);
        
        if (existingReaction.isPresent()) {
            PostReaction reaction = existingReaction.get();
            if (reaction.getReactionType() == PostReaction.ReactionType.DISLIKE) {
                // Already disliked, remove the dislike
                postReactionRepository.delete(reaction);
                post.setDislikesCount(post.getDislikesCount() - 1);
            } else {
                // Was like, change to dislike
                reaction.setReactionType(PostReaction.ReactionType.DISLIKE);
                postReactionRepository.save(reaction);
                post.setDislikesCount(post.getDislikesCount() + 1);
                post.setLikesCount(post.getLikesCount() - 1);
            }
        } else {
            // New dislike
            PostReaction reaction = new PostReaction(user, post, PostReaction.ReactionType.DISLIKE);
            postReactionRepository.save(reaction);
            post.setDislikesCount(post.getDislikesCount() + 1);
        }
        
        Post savedPost = postRepository.save(post);
        return convertToDTO(savedPost, username);
    }

    /**
     * Get user's reaction to a post
     */
    @Transactional(readOnly = true)
    public String getUserReaction(Long postId, String username) {
        return postReactionRepository.getUserReactionType(username, postId)
                .map(Enum::name)
                .orElse(null);
    }

    /**
     * Convert Post entity to DTO
     */
    private PostDTO convertToDTO(Post post) {
        return convertToDTO(post, null);
    }

    /**
     * Convert Post entity to DTO with user reaction info
     */
    private PostDTO convertToDTO(Post post, String username) {
        PostDTO dto = new PostDTO(
                post.getId(),
                post.getUser().getUsername(),
                post.getUser().getName(),
                post.getContent(),
                post.getLikesCount(),
                post.getDislikesCount()
        );

        // Set competition info if present
        if (post.getCompetition() != null) {
            dto.setCompetitionId(post.getCompetition().getId());
            dto.setCompetitionName(post.getCompetition().getName());
        }

        // Set tracks
        List<TrackDTO> tracks = post.getTracks().stream()
                .map(track -> new TrackDTO(track.getId(), track.getName(), track.getDescription()))
                .collect(Collectors.toList());
        dto.setTracks(tracks);

        // Set user's reaction if username provided
        if (username != null) {
            postReactionRepository.getUserReactionType(username, post.getId())
                    .ifPresent(reactionType -> dto.setUserReaction(reactionType.name()));
        }

        return dto;
    }
}
