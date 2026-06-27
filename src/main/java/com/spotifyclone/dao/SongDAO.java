package com.spotifyclone.dao;

import com.spotifyclone.model.Song;
import com.spotifyclone.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {

    public List<Song> findAll(int currentUserId) {
        String sql = "SELECT s.*, CASE WHEN l.user_id IS NULL THEN 0 ELSE 1 END AS is_liked" +
                     " FROM songs s LEFT JOIN likes l ON l.song_id = s.id AND l.user_id = ?" +
                     " ORDER BY s.id";
        List<Song> songs = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) songs.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("სიმღერების წამოღება ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return songs;
    }

    public List<Song> findLikedByUser(int userId) {
        String sql = "SELECT s.*, 1 AS is_liked FROM songs s" +
                     " JOIN likes l ON l.song_id = s.id WHERE l.user_id = ? ORDER BY l.liked_at DESC";
        List<Song> songs = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) songs.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("მოწონებული სიმღერების წამოღება ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return songs;
    }

    public boolean isLiked(int userId, int songId) {
        String sql = "SELECT 1 FROM likes WHERE user_id = ? AND song_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            throw new RuntimeException("ლაიქის შემოწმება ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    public void like(int userId, int songId) {
        String sql = "INSERT OR IGNORE INTO likes (user_id, song_id, liked_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            ps.setString(3, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ლაიქის დამატება ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    public void unlike(int userId, int songId) {
        String sql = "DELETE FROM likes WHERE user_id = ? AND song_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ლაიქის წაშლა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    private Song mapRow(ResultSet rs) throws SQLException {
        Song song = new Song(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("artist"),
            rs.getString("album"),
            rs.getString("cover_image_url"),
            rs.getString("stream_url"),
            rs.getInt("duration_seconds")
        );
        song.setLiked(rs.getInt("is_liked") == 1);
        return song;
    }
}
