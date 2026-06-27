package com.spotifyclone.dao;

import com.spotifyclone.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class SkipEventDAO {

    public void recordSkip(int userId) {
        String sql = "INSERT INTO skip_events (user_id, skipped_at) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("skip მოვლენის ჩაწერა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    public int countSkipsInLastHour(int userId) {
        String sql = "SELECT COUNT(*) AS cnt FROM skip_events WHERE user_id = ? AND skipped_at >= ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, LocalDateTime.now().minusHours(1).toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("cnt") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("skip-ების დათვლა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    public long minutesUntilNextSkipAvailable(int userId) {
        String sql = "SELECT MIN(skipped_at) AS oldest FROM skip_events WHERE user_id = ? AND skipped_at >= ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, LocalDateTime.now().minusHours(1).toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String oldestStr = rs.getString("oldest");
                    if (oldestStr != null) {
                        LocalDateTime oldest = LocalDateTime.parse(oldestStr);
                        LocalDateTime freeAt = oldest.plusHours(1);
                        long minutes = java.time.Duration.between(LocalDateTime.now(), freeAt).toMinutes();
                        return Math.max(minutes, 0);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("skip დროის გამოთვლა ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return 0;
    }
}
