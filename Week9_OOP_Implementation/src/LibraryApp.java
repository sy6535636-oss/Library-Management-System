import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * JavaFX GUI Entry Point for Library Management System.
 * Demonstrates GUI/Forms development using JavaFX.
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class LibraryApp extends Application {

    private Library library;

    @Override
    public void start(Stage primaryStage) {
        // Initialize library with sample data
        library = new Library("University of Bedfordshire Library");
        loadSampleData();

        // Build main layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F0F4F8;");

        // Top header
        root.setTop(buildHeader());

        // Tab pane in center
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: #F0F4F8;");

        Tab booksTab   = new Tab("📚  Books",   new BooksTab(library).getView());
        Tab membersTab = new Tab("👤  Members", new MembersTab(library).getView());
        Tab borrowTab  = new Tab("🔄  Borrow / Return", new BorrowTab(library).getView());
        Tab searchTab  = new Tab("🔍  Search",  new SearchTab(library).getView());

        tabPane.getTabs().addAll(booksTab, membersTab, borrowTab, searchTab);
        root.setCenter(tabPane);

        // Status bar at bottom
        Label statusBar = new Label("  University of Bedfordshire Library Management System  |  Student ID: 2510412225");
        statusBar.setStyle("-fx-background-color: #1B3A6B; -fx-text-fill: white; -fx-padding: 6 12; -fx-font-size: 11px;");
        statusBar.setMaxWidth(Double.MAX_VALUE);
        root.setBottom(statusBar);

        // Scene
        Scene scene = new Scene(root, 900, 650);
        primaryStage.setTitle("Library Management System — CIS096-1");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(550);
        primaryStage.show();
    }

    /** Top header bar */
    private HBox buildHeader() {
        HBox header = new HBox();
        header.setStyle("-fx-background-color: #1B3A6B; -fx-padding: 14 20;");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(12);

        Label icon  = new Label("📖");
        icon.setStyle("-fx-font-size: 26px;");

        VBox titles = new VBox(2);
        Label title = new Label("Library Management System");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label sub   = new Label("CIS096-1  |  OOP Architecture & Implementation  |  Week 9");
        sub.setStyle("-fx-text-fill: #BDD7EE; -fx-font-size: 11px;");
        titles.getChildren().addAll(title, sub);

        header.getChildren().addAll(icon, titles);
        return header;
    }

    /** Load sample books and members for demonstration */
    private void loadSampleData() {
        Librarian lib = new Librarian("STF001", "Alice Johnson", "alice@uob.ac.uk", "01234567890", "Main Desk");
        library.registerLibrarian(lib);

        library.addBook(new Book("B001", "Clean Code",                   "Robert C. Martin",   "978-0132350884", "Programming", 3), lib);
        library.addBook(new Book("B002", "The Great Gatsby",             "F. Scott Fitzgerald", "978-0743273565", "Fiction",     2), lib);
        library.addBook(new Book("B003", "Introduction to Algorithms",   "Cormen et al.",       "978-0262033848", "Computing",   2), lib);
        library.addBook(new Book("B004", "Harry Potter - Sorcerer's Stone","J.K. Rowling",      "978-0439708180", "Fantasy",     4), lib);
        library.addBook(new Book("B005", "Java: The Complete Reference", "Herbert Schildt",     "978-1260440249", "Programming", 3), lib);

        library.registerMember(new Member("MEM001", "Suraj Tamang", "suraj@student.uob.ac.uk", "07700900111"));
        library.registerMember(new Member("MEM002", "Priya Sharma", "priya@student.uob.ac.uk", "07700900222"));
        library.registerMember(new Member("MEM003", "James Carter", "james@student.uob.ac.uk", "07700900333"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
