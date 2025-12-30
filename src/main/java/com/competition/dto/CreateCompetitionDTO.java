package com.competition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CreateCompetitionDTO - Data Transfer Object for creating a new competition with questions
 * 
 * @author Competition Platform Team
 */
public class CreateCompetitionDTO {

    @NotNull(message = "Track ID is required")
    private Long trackId;

    @NotBlank(message = "Competition name is required")
    private String name;

    private String description;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    private List<CreateQuestionDTO> questions;

    // Inner class for creating questions
    public static class CreateQuestionDTO {
        @NotBlank(message = "Question text is required")
        private String questionText;

        private int pointsWeight = 10;

        @NotNull(message = "Options are required")
        private List<CreateOptionDTO> options;

        public String getQuestionText() {
            return questionText;
        }

        public void setQuestionText(String questionText) {
            this.questionText = questionText;
        }

        public int getPointsWeight() {
            return pointsWeight;
        }

        public void setPointsWeight(int pointsWeight) {
            this.pointsWeight = pointsWeight;
        }

        public List<CreateOptionDTO> getOptions() {
            return options;
        }

        public void setOptions(List<CreateOptionDTO> options) {
            this.options = options;
        }
    }

    // Inner class for creating options
    public static class CreateOptionDTO {
        @NotBlank(message = "Option text is required")
        private String optionText;

        private boolean correct = false;

        public String getOptionText() {
            return optionText;
        }

        public void setOptionText(String optionText) {
            this.optionText = optionText;
        }

        public boolean isCorrect() {
            return correct;
        }

        public void setCorrect(boolean correct) {
            this.correct = correct;
        }
    }

    // Getters and Setters

    public Long getTrackId() {
        return trackId;
    }

    public void setTrackId(Long trackId) {
        this.trackId = trackId;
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

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public List<CreateQuestionDTO> getQuestions() {
        return questions;
    }

    public void setQuestions(List<CreateQuestionDTO> questions) {
        this.questions = questions;
    }
}
