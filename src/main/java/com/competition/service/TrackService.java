package com.competition.service;

import com.competition.dto.CompetitionDTO;
import com.competition.dto.TrackDTO;
import com.competition.entity.Competition;
import com.competition.entity.FavoriteTrack;
import com.competition.entity.Track;
import com.competition.entity.User;
import com.competition.repository.CompetitionRepository;
import com.competition.repository.FavoriteTrackRepository;
import com.competition.repository.TrackRepository;
import com.competition.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * TrackService - Business Logic Layer for Track operations
 * 
 * Uses username (String) as the user identifier.
 * 
 * @author Competition Platform Team
 */
@Service
@Transactional
public class TrackService {

    private final TrackRepository trackRepository;
    private final CompetitionRepository competitionRepository;
    private final UserRepository userRepository;
    private final FavoriteTrackRepository favoriteTrackRepository;

    @Autowired
    public TrackService(TrackRepository trackRepository, 
                        CompetitionRepository competitionRepository,
                        UserRepository userRepository,
                        FavoriteTrackRepository favoriteTrackRepository) {
        this.trackRepository = trackRepository;
        this.competitionRepository = competitionRepository;
        this.userRepository = userRepository;
        this.favoriteTrackRepository = favoriteTrackRepository;
    }

    /**
     * Create a new track
     */
    public TrackDTO createTrack(TrackDTO trackDTO) {
        if (trackRepository.existsByName(trackDTO.getName())) {
            throw new RuntimeException("Track with name already exists: " + trackDTO.getName());
        }
        
        Track track = new Track(trackDTO.getName(), trackDTO.getDescription(), trackDTO.getBackgroundColor());
        Track savedTrack = trackRepository.save(track);
        return convertToDTO(savedTrack);
    }

    /**
     * Get all tracks
     */
    @Transactional(readOnly = true)
    public List<TrackDTO> getAllTracks() {
        return trackRepository.findAllByOrderByNameAsc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get track by ID
     */
    @Transactional(readOnly = true)
    public TrackDTO getTrackById(Long id) {
        Track track = trackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Track not found: " + id));
        return convertToDTO(track);
    }

    /**
     * Get tracks that a user has attempted (using username)
     */
    @Transactional(readOnly = true)
    public List<TrackDTO> getTracksAttemptedByUser(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        return trackRepository.findTracksAttemptedByUsername(username).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get the next upcoming competition for a track
     */
    @Transactional(readOnly = true)
    public CompetitionDTO getNextCompetitionForTrack(Long trackId) {
        // Verify track exists
        if (!trackRepository.existsById(trackId)) {
            throw new RuntimeException("Track not found: " + trackId);
        }

        List<Competition> upcoming = competitionRepository.findUpcomingByTrack(trackId, LocalDateTime.now());
        
        if (upcoming.isEmpty()) {
            throw new RuntimeException("No upcoming competitions for this track");
        }

        Competition next = upcoming.get(0);  // Already sorted by start time ASC
        return convertCompetitionToDTO(next);
    }

    /**
     * Convert Track entity to DTO
     */
    private TrackDTO convertToDTO(Track track) {
        return new TrackDTO(
                track.getId(),
                track.getName(),
                track.getDescription(),
                track.getBackgroundColor()
        );
    }

    /**
     * Add a track to user's favorites
     */
    public void addToFavorites(String username, Long trackId) {
        User user = userRepository.findById(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new RuntimeException("Track not found: " + trackId));

        // Check if already favorited
        if (favoriteTrackRepository.existsByUsernameAndTrackId(username, trackId)) {
            throw new RuntimeException("Track is already in favorites");
        }

        FavoriteTrack favorite = new FavoriteTrack(user, track);
        favoriteTrackRepository.save(favorite);
    }

    /**
     * Remove a track from user's favorites
     */
    public void removeFromFavorites(String username, Long trackId) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        // Verify track exists
        if (!trackRepository.existsById(trackId)) {
            throw new RuntimeException("Track not found: " + trackId);
        }

        // Check if favorited
        FavoriteTrack favorite = favoriteTrackRepository.findByUsernameAndTrackId(username, trackId)
                .orElseThrow(() -> new RuntimeException("Track is not in favorites"));

        favoriteTrackRepository.delete(favorite);
    }

    /**
     * Get all favorite tracks for a user
     */
    @Transactional(readOnly = true)
    public List<TrackDTO> getFavoriteTracks(String username) {
        // Verify user exists
        if (!userRepository.existsById(username)) {
            throw new RuntimeException("User not found: " + username);
        }

        return favoriteTrackRepository.findTracksByUsername(username).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Check if a track is in user's favorites
     */
    @Transactional(readOnly = true)
    public boolean isTrackFavorited(String username, Long trackId) {
        return favoriteTrackRepository.existsByUsernameAndTrackId(username, trackId);
    }

    /**
     * Convert Competition entity to DTO
     */
    private CompetitionDTO convertCompetitionToDTO(Competition competition) {
        CompetitionDTO dto = new CompetitionDTO();
        dto.setId(competition.getId());
        dto.setName(competition.getName());
        dto.setDescription(competition.getDescription());
        dto.setStartTime(competition.getStartTime());
        dto.setEndTime(competition.getEndTime());
        dto.setTrackId(competition.getTrack().getId());
        dto.setTrackName(competition.getTrack().getName());
        dto.setStatus("UPCOMING");
        return dto;
    }
}
