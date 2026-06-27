package com.spotifyclone.controller;

import com.spotifyclone.service.AuthService;
import com.spotifyclone.util.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        hideError();
        try {
            authService.login(usernameField.getText(), passwordField.getText());
            ViewManager.switchTo("main.fxml", "Spotify Clone", 1100, 700);
        } catch (AuthService.AuthException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void goToRegister() {
        ViewManager.switchTo("register.fxml", "Spotify Clone — რეგისტრაცია", 1000, 650);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
