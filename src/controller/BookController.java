package controller;

import database.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Book;

import java.sql.*;

/**
 * BookController.java
 *
 * Controls the Book Management screen (books.fxml).
 * Supports: Add, Update, Delete, Search books using a TableView.
 * All changes are persisted to the MySQL database.
 */
public class BookController {

    // ─── Form Fields ──────────────────────────────────────────────────────────
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField isbnField;
    @FXML private TextField quantityField;
    @FXML private TextField searchField;
    @FXML private Label     messageLabel;

    // ─── Table and Columns ────────────────────────────────────────────────────
    @FXML private TableView<Book>              bookTable;
    @FXML private TableColumn<Book, Integer>   idCol;
    @FXML private TableColumn<Book, String>    titleCol;
    @FXML private TableColumn<Book, String>    authorCol;
    @FXML private TableColumn<Book, String>    isbnCol;
    @FXML private TableColumn<Book, Integer>   quantityCol;
    @FXML private TableColumn<Book, Integer>   availableCol;

    // ─── State ────────────────────────────────────────────────────────────────
    private ObservableList<Book> allBooks    = FXCollections.observableArrayList();
    private Book                 selectedBook = null;

    // ─── Initialize ───────────────────────────────────────────────────────────

    @FXML
    private void initialize() {
        // Bind columns to Book property names (must match getter names exactly)
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        // When user clicks a row, fill the form fields
        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                selectedBook = selected;
                titleField.setText(selected.getTitle());
                authorField.setText(selected.getAuthor());
                isbnField.setText(selected.getIsbn());
                quantityField.setText(String.valueOf(selected.getQuantity()));
                showMessage("📖 Book selected: " + selected.getTitle(), "#aaa");
            }
        });

        // Live search as user types
        searchField.textProperty().addListener((obs, old, keyword) -> filterBooks(keyword));

        loadAllBooks();
    }

    // ─── Load / Search ────────────────────────────────────────────────────────

    private void loadAllBooks() {
        allBooks.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            ResultSet  rs   = conn.createStatement()
                                  .executeQuery("SELECT * FROM books ORDER BY id DESC");
            while (rs.next()) {
                allBooks.add(new Book(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getInt("quantity"),
                    rs.getInt("available")
                ));
            }
            bookTable.setItems(allBooks);
            rs.close();
        } catch (Exception e) {
            showMessage("❌ Error loading books: " + e.getMessage(), "red");
        }
    }

    private void filterBooks(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            bookTable.setItems(allBooks);
            return;
        }
        String kw = keyword.toLowerCase();
        ObservableList<Book> filtered = FXCollections.observableArrayList();
        for (Book b : allBooks) {
            if (b.getTitle().toLowerCase().contains(kw)
             || b.getAuthor().toLowerCase().contains(kw)
             || b.getIsbn().toLowerCase().contains(kw)) {
                filtered.add(b);
            }
        }
        bookTable.setItems(filtered);
    }

    // ─── CRUD Operations ──────────────────────────────────────────────────────

    /** ADD a new book to the database */
    @FXML
    private void handleAdd() {
        if (!validateForm()) return;

        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn   = isbnField.getText().trim();
        int    qty    = Integer.parseInt(quantityField.getText().trim());

        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO books (title, author, isbn, quantity, available) VALUES (?, ?, ?, ?, ?)"
            );
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setString(3, isbn);
            stmt.setInt(4, qty);
            stmt.setInt(5, qty);   // available = quantity initially

            stmt.executeUpdate();
            stmt.close();
            showMessage("✅ Book added successfully!", "green");
            clearForm();
            loadAllBooks();

        } catch (SQLIntegrityConstraintViolationException e) {
            showMessage("⚠ ISBN already exists. Use a unique ISBN.", "red");
        } catch (Exception e) {
            showMessage("❌ Error: " + e.getMessage(), "red");
        }
    }

    /** UPDATE the selected book's details */
    @FXML
    private void handleUpdate() {
        if (selectedBook == null) { showMessage("⚠ Please select a book first.", "red"); return; }
        if (!validateForm()) return;

        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn   = isbnField.getText().trim();
        int    qty    = Integer.parseInt(quantityField.getText().trim());

        // Recalculate available: keep the same number of issued copies
        int issued   = selectedBook.getQuantity() - selectedBook.getAvailable();
        int newAvail = Math.max(0, qty - issued);

        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "UPDATE books SET title=?, author=?, isbn=?, quantity=?, available=? WHERE id=?"
            );
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setString(3, isbn);
            stmt.setInt(4, qty);
            stmt.setInt(5, newAvail);
            stmt.setInt(6, selectedBook.getId());

            stmt.executeUpdate();
            stmt.close();
            showMessage("✅ Book updated successfully!", "green");
            clearForm();
            loadAllBooks();

        } catch (Exception e) {
            showMessage("❌ Error: " + e.getMessage(), "red");
        }
    }

    /** DELETE the selected book from the database */
    @FXML
    private void handleDelete() {
        if (selectedBook == null) { showMessage("⚠ Please select a book first.", "red"); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete \"" + selectedBook.getTitle() + "\"?\nThis cannot be undone.",
            ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.setTitle("Confirm Delete");

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    Connection        conn = DatabaseConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement("DELETE FROM books WHERE id = ?");
                    stmt.setInt(1, selectedBook.getId());
                    stmt.executeUpdate();
                    stmt.close();
                    showMessage("✅ Book deleted.", "green");
                    clearForm();
                    loadAllBooks();
                } catch (Exception e) {
                    showMessage("❌ Error: " + e.getMessage(), "red");
                }
            }
        });
    }

    @FXML private void handleClear() { clearForm(); }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private boolean validateForm() {
        if (titleField.getText().trim().isEmpty())    { showMessage("⚠ Title is required.",    "red"); return false; }
        if (authorField.getText().trim().isEmpty())   { showMessage("⚠ Author is required.",   "red"); return false; }
        if (isbnField.getText().trim().isEmpty())     { showMessage("⚠ ISBN is required.",     "red"); return false; }
        if (quantityField.getText().trim().isEmpty()) { showMessage("⚠ Quantity is required.", "red"); return false; }
        try {
            int q = Integer.parseInt(quantityField.getText().trim());
            if (q <= 0) { showMessage("⚠ Quantity must be > 0.", "red"); return false; }
        } catch (NumberFormatException e) {
            showMessage("⚠ Quantity must be a whole number.", "red"); return false;
        }
        return true;
    }

    private void clearForm() {
        titleField.clear(); authorField.clear();
        isbnField.clear();  quantityField.clear();
        selectedBook = null;
        bookTable.getSelectionModel().clearSelection();
        showMessage("", "black");
    }

    private void showMessage(String msg, String color) {
        messageLabel.setText(msg);
        messageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
    }
}
