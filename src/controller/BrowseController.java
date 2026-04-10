package controller;

import database.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Book;

import java.sql.*;

public class BrowseController {

    @FXML private TextField searchField;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Integer> idCol;
    @FXML private TableColumn<Book, String>  titleCol;
    @FXML private TableColumn<Book, String>  authorCol;
    @FXML private TableColumn<Book, String>  isbnCol;
    @FXML private TableColumn<Book, Integer> availableCol;
    @FXML private Label messageLabel;

    private ObservableList<Book> bookList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        loadBooks("");
    }

    @FXML
    private void handleSearch() {
        loadBooks(searchField.getText().trim());
    }

    @FXML
    private void handleRequestBook() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMsg("⚠ Please select a book to request.", "red");
            return;
        }
        if (selected.getAvailable() <= 0) {
            showMsg("❌ This book is not available right now.", "red");
            return;
        }

        // Save borrow request to DB
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO borrow_requests (user_id, book_id, status) VALUES (?, ?, 'pending')"
            );
            ps.setInt(1, LoginController.currentUser.getId());
            ps.setInt(2, selected.getId());
            ps.executeUpdate();
            ps.close();
            showMsg("✅ Request sent for: " + selected.getTitle(), "green");
        } catch (Exception e) {
            showMsg("❌ Error: " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }

    private void loadBooks(String keyword) {
        bookList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM books WHERE available > 0 AND (title LIKE ? OR author LIKE ?)"
            );
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Book b = new Book();
                b.setId(rs.getInt("id"));
                b.setTitle(rs.getString("title"));
                b.setAuthor(rs.getString("author"));
                b.setIsbn(rs.getString("isbn"));
                b.setAvailable(rs.getInt("available"));
                bookList.add(b);
            }
            bookTable.setItems(bookList);
            rs.close(); ps.close();
        } catch (Exception e) {
            showMsg("❌ Error loading books: " + e.getMessage(), "red");
        }
    }

    private void showMsg(String msg, String color) {
        messageLabel.setText(msg);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
}