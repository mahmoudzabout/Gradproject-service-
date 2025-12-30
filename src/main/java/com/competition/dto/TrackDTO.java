package com.competition.dto;

/**
 * TrackDTO - Data Transfer Object for Track
 * 
 * Used for API responses containing track information.
 * 
 * @author Competition Platform Team
 */
public class TrackDTO {
    
    private Long id;
    private String name;
    private String description;
    private String backgroundColor;

    // Default constructor
    public TrackDTO() {}

    // Full constructor
    public TrackDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // Constructor with backgroundColor
    public TrackDTO(Long id, String name, String description, String backgroundColor) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.backgroundColor = backgroundColor;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
