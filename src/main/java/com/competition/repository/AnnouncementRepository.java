package com.competition.repository;

import com.competition.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AnnouncementRepository - Data Access Layer for Announcement entity
 * 
 * @author Competition Platform Team
 */
@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    /**
     * Find all active and non-expired announcements
     */
    @Query("SELECT a FROM Announcement a WHERE a.isActive = true AND (a.expiresAt IS NULL OR a.expiresAt > :now) ORDER BY a.createdAt DESC")
    List<Announcement> findActiveAnnouncements(@Param("now") LocalDateTime now);

    /**
     * Find all announcements (including expired ones)
     */
    List<Announcement> findAllByOrderByCreatedAtDesc();

    /**
     * Deactivate expired announcements
     */
    @Modifying
    @Query("UPDATE Announcement a SET a.isActive = false WHERE a.expiresAt IS NOT NULL AND a.expiresAt < :now AND a.isActive = true")
    int deactivateExpiredAnnouncements(@Param("now") LocalDateTime now);

    /**
     * Find announcements created after a specific date
     */
    @Query("SELECT a FROM Announcement a WHERE a.createdAt > :date ORDER BY a.createdAt DESC")
    List<Announcement> findAnnouncementsAfterDate(@Param("date") LocalDateTime date);
}
