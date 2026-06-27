package com.spotifyclone.service;

import com.spotifyclone.dao.UserDAO;
import com.spotifyclone.model.User;
import com.spotifyclone.util.PasswordUtil;
import com.spotifyclone.util.SessionManager;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * რეგისტრაცია/ლოგინის ბიზნეს-ლოგიკა: ვალიდაცია, პაროლის შემოწმება, სესიის დაყენება.
 */
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private final UserDAO userDAO = new UserDAO();

    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }

    /**
     * რეგისტრაცია. აბრუნებს ახლად შექმნილ User-ს, ან აგდებს AuthException-ს
     * ვალიდაციის შეცდომის შემთხვევაში (already exists, ცარიელი ველები, სუსტი პაროლი და ა.შ.)
     */
    public User register(String username, String email, String password, String confirmPassword) throws AuthException {
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim();

        if (username.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthException("გთხოვთ შეავსოთ ყველა ველი.");
        }
        if (username.length() < 3) {
            throw new AuthException("მომხმარებლის სახელი უნდა შეიცავდეს მინიმუმ 3 სიმბოლოს.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new AuthException("გთხოვთ შეიყვანოთ ვალიდური ელ-ფოსტა.");
        }
        if (password.length() < 6) {
            throw new AuthException("პაროლი უნდა შეიცავდეს მინიმუმ 6 სიმბოლოს.");
        }
        if (!password.equals(confirmPassword)) {
            throw new AuthException("პაროლები არ ემთხვევა ერთმანეთს.");
        }
        if (userDAO.findByUsername(username).isPresent()) {
            throw new AuthException("ეს მომხმარებლის სახელი უკვე დაკავებულია.");
        }
        if (userDAO.findByEmail(email).isPresent()) {
            throw new AuthException("ამ ელ-ფოსტით უკვე არსებობს ანგარიში.");
        }

        String hash = PasswordUtil.hash(password);
        User created = userDAO.create(username, hash, email);
        SessionManager.setCurrentUser(created);
        return created;
    }

    /**
     * ლოგინი username ან email-ით. აბრუნებს User-ს, ან აგდებს AuthException-ს.
     */
    public User login(String usernameOrEmail, String password) throws AuthException {
        if (usernameOrEmail == null || usernameOrEmail.isBlank() || password == null || password.isEmpty()) {
            throw new AuthException("გთხოვთ შეავსოთ ყველა ველი.");
        }

        String identifier = usernameOrEmail.trim();
        Optional<User> userOpt = userDAO.findByUsername(identifier);
        if (userOpt.isEmpty()) {
            userOpt = userDAO.findByEmail(identifier);
        }

        if (userOpt.isEmpty() || !PasswordUtil.verify(password, userOpt.get().getPasswordHash())) {
            throw new AuthException("მომხმარებლის სახელი/ელ-ფოსტა ან პაროლი არასწორია.");
        }

        User user = userOpt.get();
        SessionManager.setCurrentUser(user);
        return user;
    }

    public void logout() {
        SessionManager.logout();
    }
}
