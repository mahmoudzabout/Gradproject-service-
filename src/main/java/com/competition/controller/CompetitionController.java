package com.competition.controller;

import com.competition.dto.AnswerSubmissionDTO;
import com.competition.dto.CompetitionDTO;
import com.competition.dto.CreateCompetitionDTO;
import com.competition.dto.QuestionDTO;
import com.competition.dto.UserDTO;
import com.competition.service.CompetitionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CompetitionController - Handles competition and MCQ endpoints
 * 
 * Uses username (String) as the user identifier.
 * Endpoint: /competitions
 * 
 * @author Competition Platform Team
 */
@RestController
@RequestMapping("/competitions")
public class CompetitionController {

    private final CompetitionService competitionService;

    @Autowired
    public CompetitionController(CompetitionService competitionService) {
        this.competitionService = competitionService;
    }

    /**
     * Create a new competition with questions and options
     * 
     * POST /competitions
     * 
     * @param dto Competition data with questions
     * @return Created competition
     */
    @PostMapping
    public ResponseEntity<CompetitionDTO> createCompetition(@Valid @RequestBody CreateCompetitionDTO dto) {
        CompetitionDTO created = competitionService.createCompetition(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get competitions, optionally filtered by user and status
     * 
     * GET /competitions?username={username}&status=attempted
     * 
     * @param username Optional username to filter by
     * @param status Optional status filter (e.g., "attempted")
     * @return List of competitions
     */
    @GetMapping
    public ResponseEntity<List<CompetitionDTO>> getCompetitions(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "status", required = false) String status) {



        if (username != null && "attempted".equalsIgnoreCase(status)) {
            // Get competitions the user has completed
            List<CompetitionDTO> competitions = competitionService.getAttemptedCompetitions(username);
            return ResponseEntity.ok(competitions);
        }else{


        }
        throw new RuntimeException("Invalid query. Use username and status=attempted");
    }

    /**
     * Get upcoming competitions for a user in their attempted tracks
     * 
     * GET /competitions/upcoming?username={username}
     * 
     * @param username The username
     * @return List of upcoming competitions
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<CompetitionDTO>> getUpcomingCompetitions(
            @RequestParam("username") String username) {
        List<CompetitionDTO> competitions = competitionService.getUpcomingCompetitionsForUser(username);
        return ResponseEntity.ok(competitions);
    }

    /**
     * Get competition by ID
     * 
     * GET /competitions/{id}
     * 
     * @param id Competition ID
     * @return Competition details
     */
    @GetMapping("/{id}")
    public ResponseEntity<CompetitionDTO> getCompetitionById(@PathVariable Long id) {
        CompetitionDTO competition = competitionService.getCompetitionById(id);
        return ResponseEntity.ok(competition);
    }

    /**
     * Enroll a user in a competition
     * 
     * POST /competitions/{id}/enroll?username={username}
     * 
     * @param id Competition ID
     * @param username The username to enroll
     * @return Success message
     */
    @PostMapping("/{id}/enroll")
    public ResponseEntity<String> enrollUser(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        competitionService.enrollUser(id, username);
        return ResponseEntity.ok("Successfully enrolled in competition");
    }

    /**
     * Get questions for a competition
     * Only works if competition is currently active
     * 
     * GET /competitions/{id}/questions
     * 
     * @param id Competition ID
     * @return List of questions with options
     */
    @GetMapping("/{id}/questions")
    public ResponseEntity<List<QuestionDTO>> getQuestions(@PathVariable Long id) {
        List<QuestionDTO> questions = competitionService.getQuestions(id);
        return ResponseEntity.ok(questions);
    }

    /**
     * Submit answers for a competition
     * Server calculates the score and saves it
     * 
     * POST /competitions/{id}/submit
     * 
     * @param id Competition ID
     * @param submission Answer submission data
     * @return Score results
     */
    @PostMapping("/{id}/submit")
    public ResponseEntity<AnswerSubmissionDTO> submitAnswers(
            @PathVariable Long id,
            @Valid @RequestBody AnswerSubmissionDTO submission) {
        AnswerSubmissionDTO result = competitionService.submitAnswers(id, submission);
        return ResponseEntity.ok(result);
    }

    /**
     * Get all users enrolled in a competition
     * 
     * GET /competitions/{id}/enrolled-users
     * 
     * @param id Competition ID
     * @return List of enrolled users
     */
    @GetMapping("/{id}/enrolled-users")
    public ResponseEntity<List<UserDTO>> getEnrolledUsers(@PathVariable Long id) {
        List<UserDTO> users = competitionService.getEnrolledUsers(id);
        return ResponseEntity.ok(users);
    }
}
