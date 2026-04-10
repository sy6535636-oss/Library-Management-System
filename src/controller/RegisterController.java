package controller;

import database.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * RegisterController.java
 *
 * Controls the Registration screen (register.fxml).
 * Validates all inputs and inserts a new user record into the database.
 */
public class RegisterController {

    @FXML private TextField     nameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private Button        registerBtn;
    @FXML private Label         messageLabel;

    /** Called automatically by JavaFX after the FXML is loaded. */
    @FXML
    private void initialize() {
        roleCombo.getItems().addAll("member", "admin");
        roleCombo.setValue("member");   // default selection
    }

    @FXML
    private void handleRegister() {
        String name            = nameField.getText().trim();
        String email           = emailField.getText().trim();
        String password        = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();
        String role            = roleCombo.getValue();

        // ── Validation ─────────────────────────────────────────────────────────
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("⚠ Please fill in all fields.", "red"); return;
        }
        if (name.length() < 2) {
            showMessage("⚠ Name must be at least 2 characters.", "red"); return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showMessage("⚠ Please enter a valid email address.", "red"); return;
        }
        if (password.length() < 6) {
            showMessage("⚠ Password must be at least 6 characters.", "red"); return;
        }
        if (!password.equals(confirmPassword)) {
            showMessage("⚠ Passwords do not match.", "red"); return;
        }

        // ── Check if email already registered ─────────────────────────────────
        try {
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement check = conn.prepareStatement("SELECT id FROM users WHERE email = ?");
            check.setString(1, email);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                showMessage("⚠ Email already registered. Please use another.", "red");
                rs.close(); check.close(); return;
            }
            rs.close(); check.close();

            // ── Insert new user ────────────────────────────────────────────────
            PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)"
            );
            insert.setString(1, name);
            insert.setString(2, email);
            insert.setString(3, password);
            insert.setString(4, role);

            int rows = insert.executeUpdate();
            insert.close();

            if (rows > 0) {
                showMessage("✅ Registered successfully! Redirecting to login...", "green");
                // Wait 1.5s then go to login
                new Thread(() -> {
                    try { Thread.sleep(1500); }
                    catch (InterruptedException ignored) {}
                    javafx.application.Platform.runLater(this::goToLogin);
                }).start();
            }

        } catch (Exception e) {
            showMessage("❌ Database error: " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBackToLogin() {
        goToLogin();
    }

    private void goToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
            Stage stage = (Stage) registerBtn.getScene().getWindow();
            stage.setTitle("Login - Library Management System");
            stage.setScene(new Scene(root, 500, 420));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showMessage(String msg, String color) {
        messageLabel.setText(msg);
        messageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
    }
}
