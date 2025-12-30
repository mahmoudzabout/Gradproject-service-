package com.competition.controller;

import com.competition.dto.CompetitionDTO;
import com.competition.dto.TrackDTO;
import com.competition.dto.UserDTO;
import com.competition.service.CompetitionService;
import com.competition.service.TrackService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * TrackController - Handles track/category endpoints
 * 
 * Uses username (String) as the user identifier.
 * Endpoint: /tracks
 * 
 * @author Competition Platform Team
 */
@RestController
@RequestMapping("/tracks")
public class TrackController {

    private final TrackService trackService;
    private final CompetitionService competitionService;

    @Autowired
    public TrackController(TrackService trackService, CompetitionService competitionService) {
        this.trackService = trackService;
        this.competitionService = competitionService;
    }

    /**
     * Create a new track
     * 
     * POST /tracks
     * 
     * @param trackDTO Track data (name,description)
     * @return Created track
     */
    @PostMapping
    public ResponseEntity<TrackDTO> createTrack(@Valid @RequestBody TrackDTO trackDTO) {
        TrackDTO created = trackService.createTrack(trackDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all tracks, optionally filtered by user's attempted tracks
     * 
     * GET /tracks
     * GET /tracks?attempted_by={username}
     * 
     * @param attemptedBy Optional username to filter tracks by
     * @return List of tracks
     */
    @GetMapping
    public ResponseEntity<List<TrackDTO>> getTracks(
            @RequestParam(name = "attempted_by", required = false) String attemptedBy) {
        
        List<TrackDTO> tracks;
        if (attemptedBy != null) {
            // Return only tracks the user has participated in
            tracks = trackService.getTracksAttemptedByUser(attemptedBy);
        } else {
            // Return all tracks
            tracks = trackService.getAllTracks();
        }
        return ResponseEntity.ok(tracks);
    }

    /**
     * Get a specific track by ID
     * 
     * GET /tracks/{id}
     * 
     * @param id Track ID
     * @return Track data
     */
    @GetMapping("/{id}")
    public ResponseEntity<TrackDTO> getTrackById(@PathVariable Long id) {
        TrackDTO track = trackService.getTrackById(id);
        return ResponseEntity.ok(track);
    }

    /**
     * Get the next upcoming competition for a specific track
     * 
     * GET /tracks/{id}/next-competition
     * 
     * @param id Track ID
     * @return Next upcoming competition
     */
    @GetMapping("/{id}/next-competition")
    public ResponseEntity<CompetitionDTO> getNextCompetition(@PathVariable Long id) {
        CompetitionDTO competition = trackService.getNextCompetitionForTrack(id);
        return ResponseEntity.ok(competition);
    }

    /**
     * Get all users enrolled in competitions of a specific track
     * 
     * GET /tracks/{id}/enrolled-users
     * 
     * @param id Track ID
     * @return List of enrolled users
     */
    @GetMapping("/{id}/enrolled-users")
    public ResponseEntity<List<UserDTO>> getEnrolledUsers(@PathVariable Long id) {
        List<UserDTO> users = competitionService.getEnrolledUsersForTrack(id);
        return ResponseEntity.ok(users);
    }

    /**
     * Add a track to user's favorites
     * 
     * POST /tracks/{id}/favorite?username={username}
     * 
     * @param id Track ID
     * @param username Username
     * @return Success message
     */
    @PostMapping("/{id}/favorite")
    public ResponseEntity<String> addToFavorites(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        trackService.addToFavorites(username, id);
        return ResponseEntity.ok("Track added to favorites");
    }

    /**
     * Remove a track from user's favorites
     * 
     * DELETE /tracks/{id}/favorite?username={username}
     * 
     * @param id Track ID
     * @param username Username
     * @return Success message
     */
    @DeleteMapping("/{id}/favorite")
    public ResponseEntity<String> removeFromFavorites(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        trackService.removeFromFavorites(username, id);
        return ResponseEntity.ok("Track removed from favorites");
    }

    /**
     * Get user's favorite tracks
     * 
     * GET /tracks/favorites?username={username}
     * 
     * @param username Username
     * @return List of favorite tracks
     */
    @GetMapping("/favorites")
    public ResponseEntity<List<TrackDTO>> getFavoriteTracks(
            @RequestParam("username") String username) {
        List<TrackDTO> tracks = trackService.getFavoriteTracks(username);
        return ResponseEntity.ok(tracks);
    }

    /**
     * Check if track is in user's favorites
     * 
     * GET /tracks/{id}/is-favorite?username={username}
     * 
     * @param id Track ID
     * @param username Username
     * @return Boolean indicating if track is favorited
     */
    @GetMapping("/{id}/is-favorite")
    public ResponseEntity<Boolean> isTrackFavorited(
            @PathVariable Long id,
            @RequestParam("username") String username) {
        boolean isFavorite = trackService.isTrackFavorited(username, id);
        return ResponseEntity.ok(isFavorite);
    }
}
