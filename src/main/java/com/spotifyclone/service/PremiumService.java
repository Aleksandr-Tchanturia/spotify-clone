package com.spotifyclone.service;

import com.spotifyclone.dao.SkipEventDAO;
import com.spotifyclone.dao.UserDAO;
import com.spotifyclone.model.User;
import com.spotifyclone.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * პრემიუმ ლოგიკა:
 *  - უფასო მომხმარებელს შეუძლია მაქსიმუმ FREE_SKIP_LIMIT (4) სიმღერის გამოტოვება ბოლო 1 საათში
 *  - პრემიუმ მომხმარებელს არანაირი შეზღუდვა არ აქვს
 *  - პრემიუმის "შეძენა" სიმულირებულია (რეალური გადახდის გარეშე) — საფასურის ჩაწერა,
 *    is_premium დაყენება და ვადის გასვლის თარიღი
 */
public class PremiumService {

    public static final int FREE_SKIP_LIMIT_PER_HOUR = 4;
    public static final double MONTHLY_PRICE = 9.99;

    private final SkipEventDAO skipEventDAO = new SkipEventDAO();
    private final UserDAO userDAO = new UserDAO();

    /**
     * ამოწმებს, შეუძლია თუ არა მომხმარებელს ამჟამად სიმღერის გამოტოვება (skip).
     * პრემიუმისთვის ყოველთვის true.
     */
    public boolean canSkip(User user) {
        if (user.isPremium() && isPremiumStillValid(user)) {
            return true;
        }
        int skipsInLastHour = skipEventDAO.countSkipsInLastHour(user.getId());
        return skipsInLastHour < FREE_SKIP_LIMIT_PER_HOUR;
    }

    public int remainingFreeSkips(User user) {
        if (user.isPremium() && isPremiumStillValid(user)) {
            return Integer.MAX_VALUE;
        }
        int used = skipEventDAO.countSkipsInLastHour(user.getId());
        return Math.max(0, FREE_SKIP_LIMIT_PER_HOUR - used);
    }

    public long minutesUntilNextSkip(User user) {
        return skipEventDAO.minutesUntilNextSkipAvailable(user.getId());
    }

    /** აღრიცხავს ახალ skip მოვლენას (მხოლოდ მაშინ უნდა გამოვიძახოთ, როცა canSkip() == true იყო). */
    public void recordSkip(User user) {
        if (!(user.isPremium() && isPremiumStillValid(user))) {
            skipEventDAO.recordSkip(user.getId());
        }
    }

    private boolean isPremiumStillValid(User user) {
        return user.getPremiumExpiresAt() == null || user.getPremiumExpiresAt().isAfter(LocalDateTime.now());
    }

    /**
     * სიმულირებული პრემიუმის შეძენა — ნამდვილი გადახდის ინტეგრაციის გარეშე,
     * ამიტომ ყოველთვის "წარმატებულია" (UI-ში გამოვაჩენთ როგორც დემო/mock checkout-ს).
     */
    public void purchasePremium(User user) {
        LocalDateTime expiresAt = LocalDateTime.now().plusMonths(1);
        userDAO.updatePremiumStatus(user.getId(), true, expiresAt);
        user.setPremium(true);
        user.setPremiumExpiresAt(expiresAt);

        String sql = "INSERT INTO payments (user_id, amount, plan, paid_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, user.getId());
            ps.setDouble(2, MONTHLY_PRICE);
            ps.setString(3, "MONTHLY");
            ps.setString(4, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("გადახდის ჩანაწერის შენახვა ვერ მოხერხდა: " + e.getMessage(), e);
        }
    }
}
