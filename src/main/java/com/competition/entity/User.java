package com.competition.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * User Entity - Represents a user in the competition platform
 * 
 * Uses username as the primary key (unique identifier).
 * Supports social features through follower/following relationships.
 * 
 * @author Competition Platform Team
 */
@Entity
@Table(name = "users")
public class User {

    /**
     * Username serves as the unique primary key
     */
    @Id
    @Column(nullable = false, length = 50)
    private String username;

    /**
     * User's display name
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * User biography/description (optional)
     */
    @Column(columnDefinition = "TEXT")
    private String bio;

    /**
     * Users that this user is following
     * Self-referential many-to-many relationship
     */
    @ManyToMany
    @JoinTable(
        name = "user_follows",
        joinColumns = @JoinColumn(name = "follower_username"),
        inverseJoinColumns = @JoinColumn(name = "following_username")
    )
    private Set<User> following = new HashSet<>();

    /**
     * Users that follow this user
     * Inverse side of the following relationship
     */
    @ManyToMany(mappedBy = "following")
    private Set<User> followers = new HashSet<>();

    /**
     * Posts created by this user
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<Post> posts = new HashSet<>();

    /**
     * Competition enrollments for this user
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<CompetitionEnrollment> enrollments = new HashSet<>();

    // Constructors

    public User() {}

    public User(String name, String username, String bio) {
        this.name = name;
        this.username = username;
        this.bio = bio;
    }

    // Helper methods for following

    /**
     * Follow another user
     * @param user User to follow
     */
    public void follow(User user) {
        this.following.add(user);
        user.getFollowers().add(this);
    }

    /**
     * Unfollow a user
     * @param user User to unfollow
     */
    public void unfollow(User user) {
        this.following.remove(user);
        user.getFollowers().remove(this);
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

    public Set<User> getFollowing() {
        return following;
    }

    public void setFollowing(Set<User> following) {
        this.following = following;
    }

    public Set<User> getFollowers() {
        return followers;
    }

    public void setFollowers(Set<User> followers) {
        this.followers = followers;
    }

    public Set<Post> getPosts() {
        return posts;
    }

    public void setPosts(Set<Post> posts) {
        this.posts = posts;
    }

    public Set<CompetitionEnrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(Set<CompetitionEnrollment> enrollments) {
        this.enrollments = enrollments;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return username != null && username.equals(user.username);
    }

    @Override
    public int hashCode() {
        return username != null ? username.hashCode() : 0;
    }
}
