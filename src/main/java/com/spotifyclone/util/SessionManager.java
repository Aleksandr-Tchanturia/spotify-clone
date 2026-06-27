package com.spotifyclone.util;

import com.spotifyclone.model.User;

/**
 * მარტივი in-memory სესია — ინახავს ვინ არის ამჟამად ავტორიზებული აპლიკაციაში.
 * Singleton, რადგან ერთ JavaFX აპლიკაციაში ერთდროულად მხოლოდ ერთი მომხმარებელია ლოგინირებული.
 */
public class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
    }
}
