package com.spotifyclone.controller;

import com.spotifyclone.model.User;
import com.spotifyclone.service.PremiumService;
import com.spotifyclone.util.PlayerContext;
import com.spotifyclone.util.SessionManager;
import com.spotifyclone.util.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;

public class PremiumController {

    @FXML private Label statusLabel;
    @FXML private Button purchaseButton;

    private final PremiumService premiumService = PlayerContext.getPremiumService();

    @FXML
    private void handlePurchase() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            ViewManager.switchTo("login.fxml", "Spotify Clone — შესვლა", 1000, 650);
            return;
        }

        // დემო/სიმულირებული გადახდა — რეალური საგადახდო ინტეგრაცია არ არის ჩართული
        premiumService.purchasePremium(user);

        String expiresStr = user.getPremiumExpiresAt() != null
                ? user.getPremiumExpiresAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                : "—";

        statusLabel.setText("✅ გილოცავთ! Premium წარმატებით გააქტიურდა. მოქმედებს: " + expiresStr + "-მდე.");
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
        statusLabel.setStyle("-fx-text-fill: #1db954;");
        purchaseButton.setDisable(true);
        purchaseButton.setText("✓ შეძენილია");
    }

    @FXML
    private void goBack() {
        ViewManager.switchTo("main.fxml", "Spotify Clone", 1100, 700);
    }
}
