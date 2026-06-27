package com.spotifyclone.dao;

import com.spotifyclone.model.User;
import com.spotifyclone.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * მონაცემთა წვდომის ფენა (DAO) users ცხრილისთვის.
 * სუფთად ჰყოფს SQL ლოგიკას ბიზნეს-ლოგიკისგან (service ფენა).
 */
public class UserDAO {

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("მომხმარებლის ძებნა ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("მომხმარებლის ძებნა ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("მომხმარებლის ძებნა ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public User create(String username, String passwordHash, String email) {
        String sql = "INSERT INTO users (username, password_hash, email, is_premium, created_at) VALUES (?, ?, ?, 0, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            String now = LocalDateTime.now().toString();
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, email);
            ps.setString(4, now);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new User(id, username, passwordHash, email, false, null, LocalDateTime.parse(now));
            }
        } catch (SQLException e) {
            throw new RuntimeException("მომხმარებლის შექმნა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    public void updatePremiumStatus(int userId, boolean premium, LocalDateTime expiresAt) {
        String sql = "UPDATE users SET is_premium = ?, premium_expires_at = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, premium ? 1 : 0);
            ps.setString(2, expiresAt == null ? null : expiresAt.toString());
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("პრემიუმ სტატუსის განახლება ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        String premiumExpiresStr = rs.getString("premium_expires_at");
        LocalDateTime premiumExpiresAt = premiumExpiresStr == null ? null : LocalDateTime.parse(premiumExpiresStr);
        String createdAtStr = rs.getString("created_at");
        LocalDateTime createdAt = createdAtStr == null ? null : LocalDateTime.parse(createdAtStr);

        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("email"),
                rs.getInt("is_premium") == 1,
                premiumExpiresAt,
                createdAt
        );
    }
}
