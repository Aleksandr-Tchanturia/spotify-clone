package com.spotifyclone.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * პაროლების უსაფრთხო ჰეშირება/შემოწმება BCrypt ალგორითმით.
 * პაროლები არასდროს ინახება plain text სახით ბაზაში.
 */
public class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean verify(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false; // არასწორი ფორმატის hash
        }
    }
}
