package controller;

import database.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label totalBooksLabel;
    @FXML private Label issuedBooksLabel;
    @FXML private Label returnedBooksLabel;
    @FXML private Label pendingFinesLabel;
    @FXML private Button manageBooksBtn;
    @FXML private Button browseBooksBtn;
    


     
    
    @FXML
    private void initialize() {
        if (LoginController.currentUser != null) {
            welcomeLabel.setText("Welcome back, " + LoginController.currentUser.getName() + "! 👋");
            userRoleLabel.setText("Logged in as: " + LoginController.currentUser.getRole().toUpperCase());

            if (!LoginController.currentUser.isAdmin()) {
                manageBooksBtn.setVisible(false);
                manageBooksBtn.setManaged(false);
                browseBooksBtn.setVisible(true);
                browseBooksBtn.setManaged(true);
            } else {
                browseBooksBtn.setVisible(false);
                browseBooksBtn.setManaged(false);
            
            }
        }
        loadStatistics();
    }

    
    private void loadStatistics() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement  stmt = conn.createStatement();
            ResultSet  rs;

            
            rs = stmt.executeQuery("SELECT COALESCE(SUM(quantity), 0) AS total FROM books");
            if (rs.next()) totalBooksLabel.setText(String.valueOf(rs.getInt("total")));

            
            rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM transactions WHERE status = 'issued'");
            if (rs.next()) issuedBooksLabel.setText(String.valueOf(rs.getInt("cnt")));

            
            rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM transactions WHERE status = 'returned'");
            if (rs.next()) returnedBooksLabel.setText(String.valueOf(rs.getInt("cnt")));

            
            rs = stmt.executeQuery(
                "SELECT COALESCE(SUM(fine), 0) AS total_fine FROM transactions WHERE status = 'issued' AND fine > 0"
            );
            if (rs.next()) {
                pendingFinesLabel.setText("Rs. " + String.format("%.2f", rs.getDouble("total_fine")));
            }

            rs.close();
            stmt.close();

        } catch (Exception e) {
            System.err.println("Error loading statistics: " + e.getMessage());
        }
    }

  

    @FXML
    private void openBookManagement() {
        openWindow("/view/books.fxml", "Book Management - Library System", 950, 620);
    }                                       

    @FXML
    private void openBrowseBooks() {
        openWindow("/view/browse_books.fxml", "Browse Books - Library System", 900, 600);
    }

    @FXML
    private void openTransactions() {        
        openWindow("/view/transactions.fxml", "Issue & Return - Library System", 1050, 650);
    }

    @FXML
    private void handleRefresh() {
        loadStatistics();
        showAlert(Alert.AlertType.INFORMATION, "Refreshed", "Statistics updated successfully.");
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Are you sure you want to logout?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Logout Confirmation");
        confirm.setHeaderText(null);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                LoginController.currentUser = null;  // clear session
                try {
                    Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
                    Stage stage = new Stage();
                    stage.setTitle("Login - Library Management System");
                    stage.setScene(new Scene(root, 500, 420));
                    stage.setResizable(false);
                    stage.show();
                   
                    ((Stage) welcomeLabel.getScene().getWindow()).close();
                } catch (Exception e) { e.printStackTrace(); }
            }
        });
    }

    

    private void openWindow(String fxmlPath, String title, double w, double h) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage  stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root, w, h));
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
