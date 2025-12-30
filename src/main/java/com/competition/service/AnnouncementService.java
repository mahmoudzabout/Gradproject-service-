package com.competition.service;

import com.competition.dto.AnnouncementDTO;
import com.competition.entity.Announcement;
import com.competition.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AnnouncementService - Business Logic Layer for Announcement operations
 * 
 * Includes scheduled task to auto-deactivate expired announcements.
 * 
 * @author Competition Platform Team
 */
@Service
@Transactional
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    @Autowired
    public AnnouncementService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    /**
     * Create a new announcement (auto-expires after one week)
     */
    public AnnouncementDTO createAnnouncement(AnnouncementDTO dto) {
        Announcement announcement;
        
        if (dto.getExpiresAt() != null) {
            announcement = new Announcement(dto.getTitle(), dto.getDescription(), dto.getExpiresAt());
        } else {
            announcement = new Announcement(dto.getTitle(), dto.getDescription());
        }
        
        Announcement saved = announcementRepository.save(announcement);
        return convertToDTO(saved);
    }

    /**
     * Get all active announcements (not expired)
     */
    @Transactional(readOnly = true)
    public List<AnnouncementDTO> getActiveAnnouncements() {
        return announcementRepository.findActiveAnnouncements(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all announcements (including expired ones)
     */
    @Transactional(readOnly = true)
    public List<AnnouncementDTO> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get announcement by ID
     */
    @Transactional(readOnly = true)
    public AnnouncementDTO getAnnouncementById(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found: " + id));
        return convertToDTO(announcement);
    }

    /**
     * Delete an announcement
     */
    public void deleteAnnouncement(Long id) {
        if (!announcementRepository.existsById(id)) {
            throw new RuntimeException("Announcement not found: " + id);
        }
        announcementRepository.deleteById(id);
    }

    /**
     * Update an announcement
     */
    public AnnouncementDTO updateAnnouncement(Long id, AnnouncementDTO dto) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found: " + id));

        if (dto.getTitle() != null) {
            announcement.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            announcement.setDescription(dto.getDescription());
        }
        if (dto.getExpiresAt() != null) {
            announcement.setExpiresAt(dto.getExpiresAt());
        }

        Announcement saved = announcementRepository.save(announcement);
        return convertToDTO(saved);
    }

    /**
     * Deactivate an announcement manually
     */
    public void deactivateAnnouncement(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found: " + id));
        announcement.setActive(false);
        announcementRepository.save(announcement);
    }

    /**
     * Scheduled task: Deactivate expired announcements
     * Runs every hour to clean up expired announcements
     */
    @Scheduled(fixedRate = 3600000) // Run every hour (3600000 ms)
    public void cleanupExpiredAnnouncements() {
        int deactivated = announcementRepository.deactivateExpiredAnnouncements(LocalDateTime.now());
        if (deactivated > 0) {
            System.out.println("Deactivated " + deactivated + " expired announcements.");
        }
    }

    /**
     * Convert Announcement entity to DTO
     */
    private AnnouncementDTO convertToDTO(Announcement announcement) {
        return new AnnouncementDTO(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getDescription(),
                announcement.getCreatedAt(),
                announcement.getExpiresAt(),
                announcement.isActive() && !announcement.isExpired()
        );
    }
}
