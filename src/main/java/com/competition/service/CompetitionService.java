package com.competition.service;

import com.competition.dto.AnswerSubmissionDTO;
import com.competition.dto.CompetitionDTO;
import com.competition.dto.CreateCompetitionDTO;
import com.competition.dto.QuestionDTO;
import com.competition.dto.UserDTO;
import com.competition.entity.*;
import com.competition.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CompetitionService - Business Logic Layer for Competition operations
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
@Service
@Transactional
public class CompetitionService {

    private final CompetitionRepository competitionRepository;
    private final CompetitionEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final TrackRepository trackRepository;

    @Autowired
    public CompetitionService(CompetitionRepository competitionRepository,
                              CompetitionEnrollmentRepository enrollmentRepository,
                              UserRepository userRepository,
                              QuestionRepository questionRepository,
                              OptionRepository optionRepository,
                              UserAnswerRepository userAnswerRepository,
                              TrackRepository trackRepository) {
        this.competitionRepository = competitionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.userAnswerRepository = userAnswerRepository;
        this.trackRepository = trackRepository;
    }

    /**
     * Create a new competition with questions and options
     */
    public CompetitionDTO createCompetition(CreateCompetitionDTO dto) {
        // Verify track exists
        Track track = trackRepository.findById(dto.getTrackId())
                .orElseThrow(() -> new RuntimeException("Track not found: " + dto.getTrackId()));

        // Validate time window
        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new RuntimeException("End time must be after start time");
        }

        // Create competition
        Competition competition = new Competition(track, dto.getName(), dto.getDescription(),
                dto.getStartTime(), dto.getEndTime());
        Competition savedCompetition = competitionRepository.save(competition);

        // Create questions and options if provided
        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            for (CreateCompetitionDTO.CreateQuestionDTO qDto : dto.getQuestions()) {
                Question question = new Question(savedCompetition, qDto.getQuestionText(), qDto.getPointsWeight());
                Question savedQuestion = questionRepository.save(question);

                if (qDto.getOptions() != null) {
                    for (CreateCompetitionDTO.CreateOptionDTO oDto : qDto.getOptions()) {
                        Option option = new Option(savedQuestion, oDto.getOptionText(), oDto.isCorrect());
                        optionRepository.save(option);
                    }
                }
            }
        }

        return convertToDTO(savedCompetition);
    }

    /**
     * Get competition by ID
     */
    @Transactional(readOnly = true)
    public CompetitionDTO getCompetitionById(Long id) {
        Competition competition = competitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Competition not found: " + id));
        return convertToDTO(competition);
    }

    /**
     * Get competitions attempted (completed) by a user
     */
    @Transactional(readOnly = true)
    public List<CompetitionDTO> getAttemptedCompetitions(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        return competitionRepository.findAttemptedByUsername(username).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get upcoming competitions in tracks that user has attempted
     */
    @Transactional(readOnly = true)
    public List<CompetitionDTO> getUpcomingCompetitionsForUser(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        return competitionRepository.findUpcomingInUserAttemptedTracksByUsername(username, LocalDateTime.now())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get the next upcoming competition for a user
     */
    @Transactional(readOnly = true)
    public CompetitionDTO getNextCompetitionForUser(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        List<Competition> upcoming = competitionRepository.findNextUpcomingForUser(username, LocalDateTime.now());
        if (upcoming.isEmpty()) {
            throw new RuntimeException("No upcoming competitions for user: " + username);
        }

        return convertToDTO(upcoming.get(0));
    }

    /**
     * Get upcoming competitions that user has NOT enrolled in yet
     */
    @Transactional(readOnly = true)
    public List<CompetitionDTO> getUpcomingNotEnrolledByUser(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        return competitionRepository.findUpcomingNotEnrolledByUser(username, LocalDateTime.now())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Enroll a user in a competition
     */
    public void enrollUser(Long competitionId, String username) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new RuntimeException("Competition not found: " + competitionId));
        
        User user = userRepository.findById(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // Check if already enrolled
        if (enrollmentRepository.existsByUsernameAndCompetitionId(username, competitionId)) {
            throw new RuntimeException("User is already enrolled in this competition");
        }

        CompetitionEnrollment enrollment = new CompetitionEnrollment(user, competition);
        enrollmentRepository.save(enrollment);
    }

    /**
     * Get questions for a competition
     * Only returns questions if competition is currently active
     */
    @Transactional(readOnly = true)
    public List<QuestionDTO> getQuestions(Long competitionId) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new RuntimeException("Competition not found: " + competitionId));

        LocalDateTime now = LocalDateTime.now();

        // Check if competition is active
        if (now.isBefore(competition.getStartTime())) {
            throw new RuntimeException("Competition has not started yet. Starts at: " + competition.getStartTime());
        }
        if (now.isAfter(competition.getEndTime())) {
            throw new RuntimeException("Competition has ended at: " + competition.getEndTime());
        }

        List<Question> questions = questionRepository.findByCompetitionId(competitionId);
        
        return questions.stream()
                .map(this::convertQuestionToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Submit answers for a competition
     */
    public AnswerSubmissionDTO submitAnswers(Long competitionId, AnswerSubmissionDTO submission) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new RuntimeException("Competition not found: " + competitionId));

        User user = userRepository.findById(submission.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found: " + submission.getUsername()));

        // Check if user is enrolled
        CompetitionEnrollment enrollment = enrollmentRepository
                .findByUsernameAndCompetitionId(submission.getUsername(), competitionId)
                .orElseThrow(() -> new RuntimeException("User is not enrolled in this competition"));

        // Check if already submitted
        if (enrollment.getFinishedAt() != null) {
            throw new RuntimeException("User has already submitted answers for this competition");
        }

        // Check if competition is active
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(competition.getStartTime()) || now.isAfter(competition.getEndTime())) {
            throw new RuntimeException("Competition is not currently active");
        }

        // Calculate score
        float totalScore = 0;
        int correctAnswers = 0;

        for (AnswerSubmissionDTO.Answer answer : submission.getAnswers()) {
            Question question = questionRepository.findById(answer.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Question not found: " + answer.getQuestionId()));

            Option selectedOption = optionRepository.findById(answer.getSelectedOptionId())
                    .orElseThrow(() -> new RuntimeException("Option not found: " + answer.getSelectedOptionId()));

            // Save user's answer
            UserAnswer userAnswer = new UserAnswer(user, question, selectedOption);
            userAnswerRepository.save(userAnswer);

            // Check if correct and add points
            if (selectedOption.isCorrect()) {
                totalScore += question.getPointsWeight();
                correctAnswers++;
            }
        }

        // Update enrollment with score
        enrollment.setTotalScore(totalScore);
        enrollment.setFinishedAt(now);
        enrollmentRepository.save(enrollment);

        // Calculate percentage
        double percentage = submission.getAnswers().size() > 0 
            ? (double) correctAnswers / submission.getAnswers().size() * 100 
            : 0.0;

        // Prepare response
        AnswerSubmissionDTO response = new AnswerSubmissionDTO();
        response.setTotalScore(totalScore);
        response.setCorrectAnswers(correctAnswers);
        response.setTotalQuestions(submission.getAnswers().size());
        response.setPercentage(percentage);
        response.setCompletedAt(now);

        return response;
    }

    /**
     * Convert Competition entity to DTO
     */
    private CompetitionDTO convertToDTO(Competition competition) {
        CompetitionDTO dto = new CompetitionDTO();
        dto.setId(competition.getId());
        dto.setName(competition.getName());
        dto.setDescription(competition.getDescription());
        dto.setStartTime(competition.getStartTime());
        dto.setEndTime(competition.getEndTime());
        dto.setTrackId(competition.getTrack().getId());
        dto.setTrackName(competition.getTrack().getName());

        // Determine status
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(competition.getStartTime())) {
            dto.setStatus("UPCOMING");
        } else if (now.isAfter(competition.getEndTime())) {
            dto.setStatus("ENDED");
        } else {
            dto.setStatus("ACTIVE");
        }

        return dto;
    }

    /**
     * Convert Question entity to DTO (without showing correct answer)
     */
    private QuestionDTO convertQuestionToDTO(Question question) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setQuestionText(question.getQuestionText());
        dto.setPointsWeight(question.getPointsWeight());

        List<QuestionDTO.OptionDTO> options = question.getOptions().stream()
                .map(opt -> new QuestionDTO.OptionDTO(opt.getId(), opt.getOptionText()))
                .collect(Collectors.toList());
        dto.setOptions(options);

        return dto;
    }

    /**
     * Get all users enrolled in a competition
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getEnrolledUsers(Long competitionId) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new RuntimeException("Competition not found: " + competitionId));

        List<CompetitionEnrollment> enrollments = enrollmentRepository.findByCompetitionId(competitionId);
        
        return enrollments.stream()
                .map(enrollment -> {
                    User user = enrollment.getUser();
                    UserDTO dto = new UserDTO(user.getUsername(), user.getName(), user.getBio());
                    dto.setTotalScore(enrollment.getTotalScore() != null ? enrollment.getTotalScore() : 0f);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Get all users enrolled in competitions of a specific track
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getEnrolledUsersForTrack(Long trackId) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new RuntimeException("Track not found: " + trackId));

        List<Competition> trackCompetitions = competitionRepository.findByTrackId(trackId);
        
        return trackCompetitions.stream()
                .flatMap(comp -> enrollmentRepository.findByCompetitionId(comp.getId()).stream())
                .map(enrollment -> {
                    User user = enrollment.getUser();
                    return new UserDTO(user.getUsername(), user.getName(), user.getBio());
                })
                .distinct()
                .collect(Collectors.toList());
    }
}
