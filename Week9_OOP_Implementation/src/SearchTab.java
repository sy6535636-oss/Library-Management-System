import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Search Tab — search books by title or author keyword.
 *
 * @author Suraj (Student ID: 2510412225)
 */
public class SearchTab {

    private Library library;
    private TableView<Book> tableView;
    private ObservableList<Book> resultData;
    private Label resultLabel;

    public SearchTab(Library library) {
        this.library = library;
    }

    public VBox getView() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F0F4F8;");

        Label title = new Label("Search Books");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1B3A6B;");

        // Search bar
        HBox searchBar = buildSearchBar();

        // Result label
        resultLabel = new Label("Enter a keyword and press Search.");
        resultLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        // Results table
        tableView = buildTable();

        root.getChildren().addAll(title, searchBar, resultLabel, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return root;
    }

    private HBox buildSearchBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: white; -fx-background-radius: 8;"
                + "-fx-border-color: #CCCCCC; -fx-border-radius: 8; -fx-padding: 12;");

        TextField tfKeyword = new TextField();
        tfKeyword.setPromptText("Enter title or author keyword...");
        tfKeyword.setPrefWidth(280);
        tfKeyword.setStyle("-fx-font-size: 13px;");
        HBox.setHgrow(tfKeyword, Priority.ALWAYS);

        ToggleGroup tg = new ToggleGroup();
        RadioButton rbTitle  = new RadioButton("By Title");
        RadioButton rbAuthor = new RadioButton("By Author");
        rbTitle.setToggleGroup(tg);
        rbAuthor.setToggleGroup(tg);
        rbTitle.setSelected(true);
        rbTitle.setStyle("-fx-font-size: 12px;");
        rbAuthor.setStyle("-fx-font-size: 12px;");

        Button btnSearch = new Button("Search");
        btnSearch.setStyle("-fx-background-color: #2E75B6; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 7 18; -fx-background-radius: 5;");

        Button btnAll = new Button("Show All");
        btnAll.setStyle("-fx-background-color: #666; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 7 14; -fx-background-radius: 5;");

        // Search action
        Runnable doSearch = () -> {
            String kw = tfKeyword.getText().trim();
            if (kw.isEmpty()) {
                resultLabel.setText("Please enter a keyword.");
                resultLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: red;");
                return;
            }
            java.util.List<Book> results = rbTitle.isSelected()
                    ? library.searchByTitle(kw)
                    : library.searchByAuthor(kw);
            resultData.setAll(results);
            String type = rbTitle.isSelected() ? "title" : "author";
            if (results.isEmpty()) {
                resultLabel.setText("No books found for " + type + " keyword: \"" + kw + "\"");
                resultLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #C00000;");
            } else {
                resultLabel.setText("Found " + results.size() + " book(s) matching " + type + ": \"" + kw + "\"");
                resultLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #217346; -fx-font-weight: bold;");
            }
        };

        btnSearch.setOnAction(e -> doSearch.run());
        tfKeyword.setOnAction(e -> doSearch.run()); // Enter key also triggers search

        btnAll.setOnAction(e -> {
            resultData.setAll(library.getAllBooks());
            resultLabel.setText("Showing all " + library.getTotalBooks() + " books.");
            resultLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");
        });

        bar.getChildren().addAll(tfKeyword, rbTitle, rbAuthor, btnSearch, btnAll);
        return bar;
    }

    private TableView<Book> buildTable() {
        TableView<Book> tv = new TableView<>();
        tv.setStyle("-fx-background-color: white;");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Book,String>  idCol   = col("ID",        "bookId",          70);
        TableColumn<Book,String>  titCol  = col("Title",     "title",           220);
        TableColumn<Book,String>  authCol = col("Author",    "author",          150);
        TableColumn<Book,String>  genCol  = col("Genre",     "genre",           100);
        TableColumn<Book,Integer> avCol   = col("Available", "availableCopies", 70);

        tv.getColumns().addAll(idCol, titCol, authCol, genCol, avCol);

        resultData = FXCollections.observableArrayList(library.getAllBooks());
        tv.setItems(resultData);
        tv.setPlaceholder(new Label("No results to display."));
        return tv;
    }

    private <T> TableColumn<Book,T> col(String name, String prop, int w) {
        TableColumn<Book,T> c = new TableColumn<>(name);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(prop));
        c.setPrefWidth(w); return c;
    }
}
