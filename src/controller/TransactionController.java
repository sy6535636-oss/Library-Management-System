package controller;

import database.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Transaction;
import javafx.scene.layout.VBox;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TransactionController {

    private static final double FINE_PER_DAY = 5.0;  // 

    // ─── Issue Section ────────────────────────────────────────────────────────
    @FXML private TextField  userIdField;
    @FXML private TextField  bookIdField;
    @FXML private DatePicker dueDatePicker;
    @FXML private Label      issueMessageLabel;
    @FXML private VBox        issueSectionBox; 

    // ─── Return Section ───────────────────────────────────────────────────────
    @FXML private TextField transactionIdField;
    @FXML private Label     finePreviewLabel;
    @FXML private Label     returnMessageLabel;

    // ─── Table ────────────────────────────────────────────────────────────────
    @FXML private TableView<Transaction>              transactionTable;
    @FXML private TableColumn<Transaction, Integer>   idCol;
    @FXML private TableColumn<Transaction, String>    userCol;
    @FXML private TableColumn<Transaction, String>    bookCol;
    @FXML private TableColumn<Transaction, String>    issueDateCol;
    @FXML private TableColumn<Transaction, String>    dueDateCol;
    @FXML private TableColumn<Transaction, String>    returnDateCol;
    @FXML private TableColumn<Transaction, Double>    fineCol;
    @FXML private TableColumn<Transaction, String>    statusCol;

    private ObservableList<Transaction> transactionList = FXCollections.observableArrayList();

    // ─── Initialize ───────────────────────────────────────────────────────────

    @FXML
    private void initialize() {
    	
    	if (LoginController.currentUser != null) {
    	    userIdField.setText(String.valueOf(LoginController.currentUser.getId()));
    	    userIdField.setEditable(false);

    	    if (!LoginController.currentUser.isAdmin()) {
    	        issueSectionBox.setVisible(false);
    	        issueSectionBox.setManaged(false);
    	    }
    	   
    	}
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        userCol.setCellValueFactory(new PropertyValueFactory<>("userName"));
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        issueDateCol.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        fineCol.setCellValueFactory(new PropertyValueFactory<>("fine"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        
        dueDatePicker.setValue(LocalDate.now().plusDays(14));

        transactionTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && "issued".equals(selected.getStatus())) {
                transactionIdField.setText(String.valueOf(selected.getId()));
                previewFine(selected.getDueDate());
            }
        });

        loadTransactions();
    }

    
    @FXML
    private void handleIssueBook() {
        if (!LoginController.currentUser.isAdmin()) {
            showIssueMsg("❌ Only admin can issue books.", "red");
            return;
        }
        String    userStr  = userIdField.getText().trim();
        String    bookStr  = bookIdField.getText().trim();
        LocalDate dueDate  = dueDatePicker.getValue();

        // Validation
        if (userStr.isEmpty() || bookStr.isEmpty() || dueDate == null) {
            showIssueMsg("⚠ Please fill in all fields.", "red"); return;
        }
        if (!dueDate.isAfter(LocalDate.now())) {
            showIssueMsg("⚠ Due date must be a future date.", "red"); return;
        }

        int userId, bookId;
        try {
            userId = Integer.parseInt(userStr);
            bookId = Integer.parseInt(bookStr);
        } catch (NumberFormatException e) {
            showIssueMsg("⚠ User ID and Book ID must be numbers.", "red"); return;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();

          
            PreparedStatement userCheck = conn.prepareStatement("SELECT id FROM users WHERE id = ?");
            userCheck.setInt(1, userId);
            ResultSet uRs = userCheck.executeQuery();
            if (!uRs.next()) { showIssueMsg("❌ User ID not found.", "red"); uRs.close(); userCheck.close(); return; }
            uRs.close(); userCheck.close();

            // Check book availability
            PreparedStatement bookCheck = conn.prepareStatement("SELECT available FROM books WHERE id = ?");
            bookCheck.setInt(1, bookId);
            ResultSet bRs = bookCheck.executeQuery();
            if (!bRs.next()) { showIssueMsg("❌ Book ID not found.", "red"); bRs.close(); bookCheck.close(); return; }
            int avail = bRs.getInt("available");
            bRs.close(); bookCheck.close();
            if (avail <= 0) { showIssueMsg("❌ No copies available for this book.", "red"); return; }

            // Insert transaction
            PreparedStatement issue = conn.prepareStatement(
                "INSERT INTO transactions (user_id, book_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'issued')"
            );
            issue.setInt(1, userId);
            issue.setInt(2, bookId);
            issue.setDate(3, Date.valueOf(LocalDate.now()));
            issue.setDate(4, Date.valueOf(dueDate));
            issue.executeUpdate();
            issue.close();

            // Decrement available count
            PreparedStatement upd = conn.prepareStatement("UPDATE books SET available = available - 1 WHERE id = ?");
            upd.setInt(1, bookId);
            upd.executeUpdate();
            upd.close();

            showIssueMsg("✅ Book issued successfully!", "green");
            userIdField.clear(); bookIdField.clear();
            dueDatePicker.setValue(LocalDate.now().plusDays(14));
            loadTransactions();

        } catch (Exception e) {
            showIssueMsg("❌ Error: " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }

    // ─── Return Book ──────────────────────────────────────────────────────────

    @FXML
    private void handleReturnBook() {
        String transStr = transactionIdField.getText().trim();
        if (transStr.isEmpty()) { showReturnMsg("⚠ Please enter a Transaction ID.", "red"); return; }

        int transId;
        try { transId = Integer.parseInt(transStr); }
        catch (NumberFormatException e) { showReturnMsg("⚠ Transaction ID must be a number.", "red"); return; }

        try {
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement get;
            if (LoginController.currentUser.isAdmin()) {
                get = conn.prepareStatement(
                    "SELECT * FROM transactions WHERE id = ? AND status = 'issued'"
                );
                get.setInt(1, transId);
            } else {
                get = conn.prepareStatement(
                    "SELECT * FROM transactions WHERE id = ? AND status = 'issued' AND user_id = ?"
                );
                get.setInt(1, transId);
                get.setInt(2, LoginController.currentUser.getId());
            }
            ResultSet rs = get.executeQuery();
            if (!rs.next()) {
                showReturnMsg("❌ Transaction not found or already returned.", "red");
                rs.close(); get.close(); return;
            }

            int       bookId   = rs.getInt("book_id");
            LocalDate dueDate  = rs.getDate("due_date").toLocalDate();
            LocalDate today    = LocalDate.now();
            rs.close(); get.close();

            // Calculate fine
            double fine = 0.0;
            if (today.isAfter(dueDate)) {
                long daysLate = ChronoUnit.DAYS.between(dueDate, today);
                fine = daysLate * FINE_PER_DAY;
            }

            // Update transaction as returned
            PreparedStatement ret = conn.prepareStatement(
                "UPDATE transactions SET return_date = ?, fine = ?, status = 'returned' WHERE id = ?"
            );
            ret.setDate(1, Date.valueOf(today));
            ret.setDouble(2, fine);
            ret.setInt(3, transId);
            ret.executeUpdate();
            ret.close();

            // Increment book's available count
            PreparedStatement upd = conn.prepareStatement("UPDATE books SET available = available + 1 WHERE id = ?");
            upd.setInt(1, bookId);
            upd.executeUpdate();
            upd.close();

            if (fine > 0) {
                showReturnMsg("📥 Returned! Fine charged: Rs. " + String.format("%.2f", fine), "orange");
            } else {
                showReturnMsg("✅ Book returned on time. No fine!", "green");
            }

            transactionIdField.clear();
            finePreviewLabel.setText("");
            loadTransactions();

        } catch (Exception e) {
            showReturnMsg("❌ Error: " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }

    @FXML private void handleRefresh() { loadTransactions(); }

    // ─── Load Table ───────────────────────────────────────────────────────────

    private void loadTransactions() {
        transactionList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql;
            ResultSet rs;

            if (LoginController.currentUser.isAdmin()) {
                sql = "SELECT t.id, t.user_id, t.book_id, u.name AS user_name, b.title AS book_title, " +
                      "t.issue_date, t.due_date, t.return_date, t.fine, t.status " +
                      "FROM transactions t " +
                      "JOIN users u ON t.user_id = u.id " +
                      "JOIN books b ON t.book_id = b.id " +
                      "ORDER BY t.id DESC";
                rs = conn.createStatement().executeQuery(sql);
            } else {
                sql = "SELECT t.id, t.user_id, t.book_id, u.name AS user_name, b.title AS book_title, " +
                      "t.issue_date, t.due_date, t.return_date, t.fine, t.status " +
                      "FROM transactions t " +
                      "JOIN users u ON t.user_id = u.id " +
                      "JOIN books b ON t.book_id = b.id " +
                      "WHERE t.user_id = ? " +
                      "ORDER BY t.id DESC";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, LoginController.currentUser.getId());
                rs = ps.executeQuery();
            }
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id"));
                t.setUserId(rs.getInt("user_id"));
                t.setBookId(rs.getInt("book_id"));
                t.setUserName(rs.getString("user_name"));
                t.setBookTitle(rs.getString("book_title"));
                t.setIssueDate(rs.getString("issue_date"));
                t.setDueDate(rs.getString("due_date"));
                String ret = rs.getString("return_date");
                t.setReturnDate(ret != null ? ret : "—");
                t.setFine(rs.getDouble("fine"));
                t.setStatus(rs.getString("status"));
                transactionList.add(t);
            }
            transactionTable.setItems(transactionList);
            rs.close();
        } catch (Exception e) {
            System.err.println("Error loading transactions: " + e.getMessage());
        }
    }


    private void previewFine(String dueDateStr) {
        try {
            LocalDate due   = LocalDate.parse(dueDateStr);
            LocalDate today = LocalDate.now();
            if (today.isAfter(due)) {
                long   days = ChronoUnit.DAYS.between(due, today);
                double fine = days * FINE_PER_DAY;
                finePreviewLabel.setText("⚠ Overdue " + days + " day(s) — Fine: Rs. " + String.format("%.2f", fine));
                finePreviewLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                finePreviewLabel.setText("✅ No fine (not overdue)");
                finePreviewLabel.setStyle("-fx-text-fill: green;");
            }
        } catch (Exception ignored) { finePreviewLabel.setText(""); }
    }


    private void showIssueMsg(String msg, String color) {
        issueMessageLabel.setText(msg);
        issueMessageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
    private void showReturnMsg(String msg, String color) {
        returnMessageLabel.setText(msg);
        returnMessageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
}
