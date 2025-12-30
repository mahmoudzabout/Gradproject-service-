package com.competition.controller;

import com.competition.dto.AnnouncementDTO;
import com.competition.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AnnouncementController - Handles announcement endpoints
 * 
 * Announcements auto-expire after one week by default.
 * Endpoint: /announcements
 * 
 * @author Competition Platform Team
 */
@RestController
@RequestMapping("/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @Autowired
    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    /**
     * Create a new announcement
     * Auto-expires after one week by default, or use custom expiresAt
     * 
     * POST /announcements
     * 
     * @param dto Announcement data (title, description, optional expiresAt)
     * @return Created announcement
     */
    @PostMapping
    public ResponseEntity<AnnouncementDTO> createAnnouncement(@Valid @RequestBody AnnouncementDTO dto) {
        AnnouncementDTO created = announcementService.createAnnouncement(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all active announcements (not expired)
     * 
     * GET /announcements
     * 
     * @return List of active announcements
     */
    @GetMapping
    public ResponseEntity<List<AnnouncementDTO>> getActiveAnnouncements() {
        List<AnnouncementDTO> announcements = announcementService.getActiveAnnouncements();
        return ResponseEntity.ok(announcements);
    }

    /**
     * Get all announcements (including expired and inactive)
     * 
     * GET /announcements/all
     * 
     * @return List of all announcements
     */
    @GetMapping("/all")
    public ResponseEntity<List<AnnouncementDTO>> getAllAnnouncements() {
        List<AnnouncementDTO> announcements = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(announcements);
    }

    /**
     * Get a specific announcement by ID
     * 
     * GET /announcements/{id}
     * 
     * @param id Announcement ID
     * @return Announcement data
     */
    @GetMapping("/{id}")
    public ResponseEntity<AnnouncementDTO> getAnnouncementById(@PathVariable Long id) {
        AnnouncementDTO announcement = announcementService.getAnnouncementById(id);
        return ResponseEntity.ok(announcement);
    }

    /**
     * Update an announcement
     * 
     * PUT /announcements/{id}
     * 
     * @param id Announcement ID
     * @param dto Updated announcement data
     * @return Updated announcement
     */
    @PutMapping("/{id}")
    public ResponseEntity<AnnouncementDTO> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody AnnouncementDTO dto) {
        AnnouncementDTO updated = announcementService.updateAnnouncement(id, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete an announcement
     * 
     * DELETE /announcements/{id}
     * 
     * @param id Announcement ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok("Announcement deleted successfully");
    }

    /**
     * Deactivate an announcement (without deleting)
     * 
     * POST /announcements/{id}/deactivate
     * 
     * @param id Announcement ID
     * @return Success message
     */
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateAnnouncement(@PathVariable Long id) {
        announcementService.deactivateAnnouncement(id);
        return ResponseEntity.ok("Announcement deactivated successfully");
    }
}
