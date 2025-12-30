package com.competition.dto;

import java.util.List;

/**
 * QuestionDTO - Data Transfer Object for Question
 * 
 * Used for API responses containing question and options information.
 * 
 * @author Competition Platform Team
 */
public class QuestionDTO {
    
    private Long id;
    private String questionText;
    private Integer pointsWeight;
    private List<OptionDTO> options;

    // Default constructor
    public QuestionDTO() {}

    // Full constructor
    public QuestionDTO(Long id, String questionText, Integer pointsWeight, List<OptionDTO> options) {
        this.id = id;
        this.questionText = questionText;
        this.pointsWeight = pointsWeight;
        this.options = options;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Integer getPointsWeight() {
        return pointsWeight;
    }

    public void setPointsWeight(Integer pointsWeight) {
        this.pointsWeight = pointsWeight;
    }

    public List<OptionDTO> getOptions() {
        return options;
    }

    public void setOptions(List<OptionDTO> options) {
        this.options = options;
    }

    /**
     * Inner DTO class for Option
     */
    public static class OptionDTO {
        private Long id;
        private String optionText;

        public OptionDTO() {}

        public OptionDTO(Long id, String optionText) {
            this.id = id;
            this.optionText = optionText;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getOptionText() {
            return optionText;
        }

        public void setOptionText(String optionText) {
            this.optionText = optionText;
        }
    }
}
