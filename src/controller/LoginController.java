package controller;

import database.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button        loginBtn;
    @FXML private Label         messageLabel;

    
    public static User currentUser = null;

    
    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showMessage("⚠ Please fill in all fields.", "red");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showMessage("⚠ Please enter a valid email address.", "red");
            return;
        }
        if (password.length() < 6) {
            showMessage("⚠ Password must be at least 6 characters.", "red");
            return;
        }

        // ── Query the database ─────────────────────────────────────────────────
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
          
                currentUser = new User(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role")
                );

                showMessage("✅ Login successful! Welcome " + currentUser.getName(), "green");
                openDashboard();

            } else {
                showMessage("❌ Invalid email or password. Try again.", "red");
            }

            rs.close();
            stmt.close();

        } catch (Exception e) {
            showMessage("❌ Database error: " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }

    // ─── Navigate to Registration Page ────────────────────────────────────────

    @FXML
    private void handleGoToRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/register.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Register - Library Management System");
            stage.setScene(new Scene(root, 1000, 600));
            stage.show();
        } catch (Exception e) {
            showMessage("Error opening registration page.", "red");
            e.printStackTrace();
        }
    }


    private void openDashboard() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Dashboard - Library Management System");
            stage.setScene(new Scene(root, 950, 620));
            stage.show();

            // Close the login window
            ((Stage) loginBtn.getScene().getWindow()).close();

        } catch (Exception e) {
            showMessage("Error opening dashboard: " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }


    private void showMessage(String msg, String color) {
        messageLabel.setText(msg);
        messageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
    }
}
