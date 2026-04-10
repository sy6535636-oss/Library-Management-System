import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

/**
 * Books Tab — displays all books in a TableView.
 * Allows adding new books and removing existing ones.
 *
 * @author Suraj (Student ID: 2510412225)
 */
public class BooksTab {

    private Library library;
    private TableView<Book> tableView;
    private ObservableList<Book> bookData;
    private Label statusLabel;

    public BooksTab(Library library) {
        this.library = library;
    }

    /** Builds and returns the full Books tab layout */
    public VBox getView() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F0F4F8;");

        // Section title
        Label title = new Label("Book Inventory");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1B3A6B;");

        // Table
        tableView = buildTable();

        // Add book form
        TitledPane addForm = buildAddForm();

        // Status label
        statusLabel = new Label("");
        statusLabel.setStyle("-fx-font-size: 12px;");

        // Stats row
        HBox stats = buildStats();

        root.getChildren().addAll(title, stats, tableView, addForm, statusLabel);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return root;
    }

    /** Builds the main books TableView */
    private TableView<Book> buildTable() {
        TableView<Book> tv = new TableView<>();
        tv.setStyle("-fx-background-color: white;");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Book,String> idCol    = col("Book ID",    "bookId",         80);
        TableColumn<Book,String> titleCol = col("Title",      "title",          200);
        TableColumn<Book,String> authCol  = col("Author",     "author",         150);
        TableColumn<Book,String> genCol   = col("Genre",      "genre",          100);
        TableColumn<Book,String> isbnCol  = col("ISBN",       "isbn",           130);
        TableColumn<Book,Integer> totCol  = intCol("Total",   "totalCopies",    60);
        TableColumn<Book,Integer> avCol   = intCol("Available","availableCopies",70);

        tv.getColumns().addAll(idCol, titleCol, authCol, genCol, isbnCol, totCol, avCol);

        // Load data
        bookData = FXCollections.observableArrayList(library.getAllBooks());
        tv.setItems(bookData);
        tv.setPlaceholder(new Label("No books in library yet."));
        return tv;
    }

    /** Builds the add book collapsible form */
    private TitledPane buildAddForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));

        TextField tfId     = field("e.g. B006");
        TextField tfTitle  = field("Book title");
        TextField tfAuthor = field("Author name");
        TextField tfGenre  = field("Genre");
        TextField tfIsbn   = field("ISBN");
        TextField tfCopies = field("1");

        grid.add(label("Book ID:"),  0, 0); grid.add(tfId,     1, 0);
        grid.add(label("Title:"),    2, 0); grid.add(tfTitle,  3, 0);
        grid.add(label("Author:"),   0, 1); grid.add(tfAuthor, 1, 1);
        grid.add(label("Genre:"),    2, 1); grid.add(tfGenre,  3, 1);
        grid.add(label("ISBN:"),     0, 2); grid.add(tfIsbn,   1, 2);
        grid.add(label("Copies:"),   2, 2); grid.add(tfCopies, 3, 2);

        Button btnAdd = styledButton("Add Book", "#2E75B6");
        Button btnDel = styledButton("Remove Selected", "#C00000");

        // Add book action
        btnAdd.setOnAction(e -> {
            String id     = tfId.getText().trim();
            String title  = tfTitle.getText().trim();
            String author = tfAuthor.getText().trim();
            String genre  = tfGenre.getText().trim();
            String isbn   = tfIsbn.getText().trim();
            String copies = tfCopies.getText().trim();

            if (id.isEmpty() || title.isEmpty() || author.isEmpty()) {
                showStatus("Please fill in Book ID, Title and Author.", "red");
                return;
            }
            int numCopies = 1;
            try { numCopies = Integer.parseInt(copies); }
            catch (NumberFormatException ex) { numCopies = 1; }

            Book book = new Book(id, title, author, isbn.isEmpty()?"N/A":isbn,
                                  genre.isEmpty()?"General":genre, numCopies);
            library.addBook(book, null);
            refreshTable();
            showStatus("Book added: " + title, "green");
            tfId.clear(); tfTitle.clear(); tfAuthor.clear();
            tfGenre.clear(); tfIsbn.clear(); tfCopies.setText("1");
        });

        // Remove selected book action
        btnDel.setOnAction(e -> {
            Book selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) { showStatus("Select a book to remove.", "red"); return; }
            library.removeBook(selected.getBookId());
            refreshTable();
            showStatus("Book removed: " + selected.getTitle(), "green");
        });

        HBox buttons = new HBox(10, btnAdd, btnDel);
        buttons.setPadding(new Insets(4, 12, 0, 12));

        VBox formContent = new VBox(8, grid, buttons);

        TitledPane pane = new TitledPane("+ Add New Book", formContent);
        pane.setExpanded(false);
        pane.setStyle("-fx-font-weight: bold; -fx-text-fill: #1B3A6B;");
        return pane;
    }

    /** Stats summary row */
    private HBox buildStats() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Label total = statLabel("Total Books: " + library.getTotalBooks(), "#1B3A6B");
        Label avail = statLabel("Available: " + library.countAvailableBooks(), "#217346");
        box.getChildren().addAll(total, avail);
        return box;
    }

    private void refreshTable() {
        bookData.setAll(library.getAllBooks());
        tableView.refresh();
    }

    private void showStatus(String msg, String color) {
        statusLabel.setText(msg);
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + color + ";");
    }

    // ── helpers ──────────────────────────────────────────────────────
    private <T> TableColumn<Book,T> col(String name, String prop, int w) {
        TableColumn<Book,T> c = new TableColumn<>(name);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }
    private TableColumn<Book,Integer> intCol(String name, String prop, int w) {
        return col(name, prop, w);
    }
    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(160);
        return tf;
    }
    private Label label(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        return l;
    }
    private Label statLabel(String txt, String color) {
        Label l = new Label(txt);
        l.setStyle("-fx-background-color: white; -fx-border-color: " + color
                + "; -fx-border-radius: 4; -fx-background-radius: 4;"
                + "-fx-padding: 4 10; -fx-font-size: 12px; -fx-text-fill: " + color
                + "; -fx-font-weight: bold;");
        return l;
    }
    private Button styledButton(String txt, String color) {
        Button b = new Button(txt);
        b.setStyle("-fx-background-color: " + color
                + "; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-padding: 6 16; -fx-background-radius: 5; -fx-font-size: 12px;");
        return b;
    }
}
