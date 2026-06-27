package com.spotifyclone.util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_FOLDER = System.getProperty("user.home") + File.separator + ".spotifyclone";
    private static final String DB_PATH = DB_FOLDER + File.separator + "spotifyclone.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;
    private static Connection connection;

    private DatabaseManager() {}

    public static synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                File folder = new File(DB_FOLDER);
                if (!folder.exists()) folder.mkdirs();
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON;");
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("ბაზასთან დაკავშირება ვერ მოხერხდა: " + e.getMessage(), e);
        }
        return connection;
    }

    public static void initialize() {
        try (Statement st = getConnection().createStatement()) {

            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE NOT NULL," +
                "password_hash TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "is_premium INTEGER NOT NULL DEFAULT 0," +
                "premium_expires_at TEXT," +
                "created_at TEXT NOT NULL)");

            st.execute("CREATE TABLE IF NOT EXISTS songs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "artist TEXT NOT NULL," +
                "album TEXT," +
                "cover_image_url TEXT," +
                "stream_url TEXT NOT NULL," +
                "duration_seconds INTEGER NOT NULL DEFAULT 0)");

            st.execute("CREATE TABLE IF NOT EXISTS likes (" +
                "user_id INTEGER NOT NULL," +
                "song_id INTEGER NOT NULL," +
                "liked_at TEXT NOT NULL," +
                "PRIMARY KEY (user_id, song_id)," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE)");

            st.execute("CREATE TABLE IF NOT EXISTS skip_events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "skipped_at TEXT NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

            st.execute("CREATE TABLE IF NOT EXISTS payments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "amount REAL NOT NULL," +
                "plan TEXT NOT NULL," +
                "paid_at TEXT NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

        } catch (SQLException e) {
            throw new RuntimeException("ბაზის ცხრილების შექმნა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }
}
