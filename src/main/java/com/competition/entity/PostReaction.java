package com.competition.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * PostReaction Entity - Represents a user's like/dislike on a post
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "post_reactions")
@IdClass(PostReactionId.class)
public class PostReaction {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "username", nullable = false)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    /**
     * Reaction type: LIKE or DISLIKE
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReactionType reactionType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public enum ReactionType {
        LIKE,
        DISLIKE
    }

    // Default constructor
    public PostReaction() {}

    // Constructor
    public PostReaction(User user, Post post, ReactionType reactionType) {
        this.user = user;
        this.post = post;
        this.reactionType = reactionType;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Post getPost() {
        return post;
    }

    public void setPost(Post post) {
        this.post = post;
    }

    public ReactionType getReactionType() {
        return reactionType;
    }

    public void setReactionType(ReactionType reactionType) {
        this.reactionType = reactionType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
