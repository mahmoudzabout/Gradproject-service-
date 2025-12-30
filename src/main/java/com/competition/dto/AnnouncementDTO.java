package com.competition.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * AnnouncementDTO - Data Transfer Object for Announcement operations
 * 
 * @author Competition Platform Team
 */
public class AnnouncementDTO {

    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private boolean active;

    // Constructors

    public AnnouncementDTO() {}

    public AnnouncementDTO(Long id, String title, String description, LocalDateTime createdAt, 
                           LocalDateTime expiresAt, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.active = active;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
