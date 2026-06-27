package com.spotifyclone.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DataSeeder {

    private static final String[][] SONGS = {
        {"Midnight Drive",   "SoundHelix Collective", "Night Sessions",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",  "300"},
        {"Electric Sky",     "SoundHelix Collective", "Night Sessions",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",  "260"},
        {"Golden Hour",      "Aurora Waves",          "Sunset Tapes",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",  "240"},
        {"City Lights",      "Aurora Waves",          "Sunset Tapes",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",  "280"},
        {"Open Road",        "The Wanderers",         "Highway",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",  "310"},
        {"Neon Rain",        "The Wanderers",         "Highway",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",  "270"},
        {"Quiet Storm",      "Echo Valley",           "Reflections",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",  "290"},
        {"Sunrise Drift",    "Echo Valley",           "Reflections",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",  "255"},
        {"Velvet Night",     "Crimson Tide",          "After Hours",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",  "320"},
        {"Afterglow",        "Crimson Tide",          "After Hours",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3", "265"},
        {"Wildflower",       "Northern Lights",       "Horizons",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3", "275"},
        {"Paper Planes",     "Northern Lights",       "Horizons",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3", "230"},
        {"Crystal Echo",     "Velvet Sun",            "Mirrors",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3", "300"},
        {"Lost & Found",     "Velvet Sun",            "Mirrors",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3", "285"},
        {"Borrowed Time",    "Glass Horizon",         "Departures",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3", "295"},
        {"Static Bloom",     "Glass Horizon",         "Departures",
         "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3", "250"},
    };

    private DataSeeder() {}

    public static void seedIfEmpty() {
        Connection conn = DatabaseManager.getConnection();
        try (Statement check = conn.createStatement();
             ResultSet rs = check.executeQuery("SELECT COUNT(*) AS cnt FROM songs")) {

            int count = rs.next() ? rs.getInt("cnt") : 0;
            if (count > 0) return;

            String insertSql = "INSERT INTO songs (title, artist, album, cover_image_url, stream_url, duration_seconds) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                int coverSeed = 1;
                for (String[] s : SONGS) {
                    ps.setString(1, s[0]);
                    ps.setString(2, s[1]);
                    ps.setString(3, s[2]);
                    ps.setString(4, "https://picsum.photos/seed/sc" + coverSeed + "/300/300");
                    ps.setString(5, s[3]);
                    ps.setInt(6, Integer.parseInt(s[4]));
                    ps.addBatch();
                    coverSeed++;
                }
                ps.executeBatch();
            }
        } catch (SQLException e) {
            throw new RuntimeException("seed მონაცემების ჩატვირთვა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }
}
