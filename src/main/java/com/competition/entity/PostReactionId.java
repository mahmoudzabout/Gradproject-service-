package com.competition.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * PostReactionId - Composite primary key for PostReaction
 * 
 * @author Competition Platform Team
 */
public class PostReactionId implements Serializable {

    private String user;  // Maps to User.username
    private Long post;    // Maps to Post.id

    // Default constructor
    public PostReactionId() {}

    // Constructor
    public PostReactionId(String user, Long post) {
        this.user = user;
        this.post = post;
    }

    // Getters and Setters

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Long getPost() {
        return post;
    }

    public void setPost(Long post) {
        this.post = post;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PostReactionId that = (PostReactionId) o;
        return Objects.equals(user, that.user) && Objects.equals(post, that.post);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, post);
    }
}
