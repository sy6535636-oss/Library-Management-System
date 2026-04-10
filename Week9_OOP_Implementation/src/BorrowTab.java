import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Borrow/Return Tab — the core transaction form.
 * Handles borrowing and returning books with live feedback.
 *
 * @author Suraj (Student ID: 2510412225)
 */
public class BorrowTab {

    private Library library;
    private TableView<BorrowRecord> tableView;
    private ObservableList<BorrowRecord> recordData;
    private Label statusLabel;

    public BorrowTab(Library library) {
        this.library = library;
    }

    public VBox getView() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F0F4F8;");

        Label title = new Label("Borrow / Return Books");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1B3A6B;");

        // Action forms side by side
        HBox forms = new HBox(16, buildBorrowForm(), buildReturnForm());
        forms.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(forms.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(forms.getChildren().get(1), Priority.ALWAYS);

        // Status label
        statusLabel = new Label("Select an action above.");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        // Records table
        Label recTitle = new Label("Transaction History");
        recTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1B3A6B;");

        tableView = buildTable();

        root.getChildren().addAll(title, forms, statusLabel, recTitle, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return root;
    }

    /** Borrow form card */
    private VBox buildBorrowForm() {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #E8F4E8; -fx-background-radius: 8;"
                + "-fx-border-color: #217346; -fx-border-radius: 8; -fx-padding: 14;");
        card.setMaxWidth(400);

        Label cardTitle = new Label("Borrow a Book");
        cardTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1A5B34;");

        TextField tfMemberId = field("Member ID (e.g. MEM001)");
        TextField tfBookId   = field("Book ID (e.g. B001)");

        Button btn = new Button("Borrow Book");
        btn.setStyle("-fx-background-color: #217346; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 7 20; -fx-background-radius: 5;");
        btn.setMaxWidth(Double.MAX_VALUE);

        btn.setOnAction(e -> {
            String mid = tfMemberId.getText().trim();
            String bid = tfBookId.getText().trim();
            if (mid.isEmpty() || bid.isEmpty()) {
                showStatus("Both Member ID and Book ID are required.", "red"); return;
            }
            boolean ok = library.borrowBook(mid, bid);
            if (ok) {
                showStatus("✔  Borrowed successfully!", "#217346");
                refreshTable();
            } else {
                showStatus("✘  Borrow failed — check IDs or availability.", "red");
            }
            tfMemberId.clear(); tfBookId.clear();
        });

        card.getChildren().addAll(cardTitle,
                label("Member ID:"), tfMemberId,
                label("Book ID:"),   tfBookId,
                btn);
        return card;
    }

    /** Return form card */
    private VBox buildReturnForm() {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #EAF1FB; -fx-background-radius: 8;"
                + "-fx-border-color: #2E75B6; -fx-border-radius: 8; -fx-padding: 14;");
        card.setMaxWidth(400);

        Label cardTitle = new Label("Return a Book");
        cardTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1B3A6B;");

        TextField tfMemberId = field("Member ID (e.g. MEM001)");
        TextField tfBookId   = field("Book ID (e.g. B001)");

        Button btn = new Button("Return Book");
        btn.setStyle("-fx-background-color: #2E75B6; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 7 20; -fx-background-radius: 5;");
        btn.setMaxWidth(Double.MAX_VALUE);

        btn.setOnAction(e -> {
            String mid = tfMemberId.getText().trim();
            String bid = tfBookId.getText().trim();
            if (mid.isEmpty() || bid.isEmpty()) {
                showStatus("Both Member ID and Book ID are required.", "red"); return;
            }
            boolean ok = library.returnBook(mid, bid);
            if (ok) {
                showStatus("✔  Book returned successfully!", "#2E75B6");
                refreshTable();
            } else {
                showStatus("✘  Return failed — check IDs.", "red");
            }
            tfMemberId.clear(); tfBookId.clear();
        });

        card.getChildren().addAll(cardTitle,
                label("Member ID:"), tfMemberId,
                label("Book ID:"),   tfBookId,
                btn);
        return card;
    }

    /** Transaction records table */
    private TableView<BorrowRecord> buildTable() {
        TableView<BorrowRecord> tv = new TableView<>();
        tv.setStyle("-fx-background-color: white;");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<BorrowRecord,String> recCol  = col("Record ID",   "recordId",   80);
        TableColumn<BorrowRecord,String> memCol  = col("Member",      "memberName", 120);
        TableColumn<BorrowRecord,String> bookCol = col("Book",        "bookTitle",  180);
        TableColumn<BorrowRecord,String> borCol  = col("Borrow Date", "borrowDate", 100);
        TableColumn<BorrowRecord,String> dueCol  = col("Due Date",    "dueDate",    100);
        TableColumn<BorrowRecord,String> retCol  = col("Status",      "returnDate", 110);

        // Custom status cell
        retCol.setCellValueFactory(data -> {
            BorrowRecord r = data.getValue();
            String status = r.isReturned() ? "Returned"
                          : r.isOverdue()  ? "OVERDUE"
                          : "Active";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        retCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                if ("OVERDUE".equals(item))  setStyle("-fx-text-fill: #C00000; -fx-font-weight: bold;");
                else if ("Returned".equals(item)) setStyle("-fx-text-fill: #217346;");
                else                              setStyle("-fx-text-fill: #2E75B6;");
            }
        });

        tv.getColumns().addAll(recCol, memCol, bookCol, borCol, dueCol, retCol);

        recordData = FXCollections.observableArrayList(library.getBorrowRecords());
        tv.setItems(recordData);
        tv.setPlaceholder(new Label("No transactions yet."));
        return tv;
    }

    private void refreshTable() {
        recordData.setAll(library.getBorrowRecords());
        tableView.refresh();
    }

    private void showStatus(String msg, String color) {
        statusLabel.setText(msg);
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + color
                + "; -fx-font-weight: bold;");
    }

    private <T> TableColumn<BorrowRecord,T> col(String name, String prop, int w) {
        TableColumn<BorrowRecord,T> c = new TableColumn<>(name);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(prop));
        c.setPrefWidth(w); return c;
    }
    private TextField field(String p) {
        TextField tf = new TextField(); tf.setPromptText(p); return tf;
    }
    private Label label(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;"); return l;
    }
}
