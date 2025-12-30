package com.competition.repository;

import com.competition.entity.FavoriteTrack;
import com.competition.entity.FavoriteTrackId;
import com.competition.entity.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * FavoriteTrackRepository - Data Access Layer for FavoriteTrack entity
 * 
 * @author Competition Platform Team
 */
@Repository
public interface FavoriteTrackRepository extends JpaRepository<FavoriteTrack, FavoriteTrackId> {

    /**
     * Find favorite track by username and track ID
     */
    @Query("SELECT ft FROM FavoriteTrack ft WHERE ft.user.username = :username AND ft.track.id = :trackId")
    Optional<FavoriteTrack> findByUsernameAndTrackId(@Param("username") String username, @Param("trackId") Long trackId);

    /**
     * Check if track is favorited by user
     */
    @Query("SELECT COUNT(ft) > 0 FROM FavoriteTrack ft WHERE ft.user.username = :username AND ft.track.id = :trackId")
    boolean existsByUsernameAndTrackId(@Param("username") String username, @Param("trackId") Long trackId);

    /**
     * Find all favorite tracks for a user
     */
    @Query("SELECT ft.track FROM FavoriteTrack ft WHERE ft.user.username = :username ORDER BY ft.addedAt DESC")
    List<Track> findTracksByUsername(@Param("username") String username);

    /**
     * Count favorites for a user
     */
    @Query("SELECT COUNT(ft) FROM FavoriteTrack ft WHERE ft.user.username = :username")
    long countByUsername(@Param("username") String username);

    /**
     * Delete favorite by username and track ID
     */
    @Query("DELETE FROM FavoriteTrack ft WHERE ft.user.username = :username AND ft.track.id = :trackId")
    void deleteByUsernameAndTrackId(@Param("username") String username, @Param("trackId") Long trackId);
}
