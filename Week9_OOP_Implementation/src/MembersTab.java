import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Members Tab — view all members and register new ones.
 *
 * @author Suraj (Student ID: 2510412225)
 */
public class MembersTab {

    private Library library;
    private TableView<Member> tableView;
    private ObservableList<Member> memberData;
    private Label statusLabel;

    public MembersTab(Library library) {
        this.library = library;
    }

    public VBox getView() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F0F4F8;");

        Label title = new Label("Registered Members");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1B3A6B;");

        tableView = buildTable();

        TitledPane addForm = buildAddForm();

        statusLabel = new Label("");
        statusLabel.setStyle("-fx-font-size: 12px;");

        HBox stats = buildStats();

        root.getChildren().addAll(title, stats, tableView, addForm, statusLabel);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return root;
    }

    private TableView<Member> buildTable() {
        TableView<Member> tv = new TableView<>();
        tv.setStyle("-fx-background-color: white;");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Member,String> idCol    = col("Member ID",    "memberId",          90);
        TableColumn<Member,String> nameCol  = col("Name",         "name",              160);
        TableColumn<Member,String> emailCol = col("Email",        "email",             180);
        TableColumn<Member,String> phoneCol = col("Phone",        "phoneNumber",       120);
        TableColumn<Member,Integer> borCol  = col("Curr. Borrowed","currentBorrowCount",90);
        TableColumn<Member,Integer> totCol  = col("Total Borrowed","totalBorrowedCount",90);

        tv.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, borCol, totCol);

        memberData = FXCollections.observableArrayList(library.getAllMembers());
        tv.setItems(memberData);
        tv.setPlaceholder(new Label("No members registered yet."));
        return tv;
    }

    private TitledPane buildAddForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));

        TextField tfId    = field("e.g. MEM004");
        TextField tfName  = field("Full name");
        TextField tfEmail = field("email@student.uob.ac.uk");
        TextField tfPhone = field("Phone number");

        grid.add(label("Member ID:"), 0, 0); grid.add(tfId,    1, 0);
        grid.add(label("Name:"),      2, 0); grid.add(tfName,  3, 0);
        grid.add(label("Email:"),     0, 1); grid.add(tfEmail, 1, 1);
        grid.add(label("Phone:"),     2, 1); grid.add(tfPhone, 3, 1);

        Button btnAdd = styledButton("Register Member", "#2E75B6");
        Button btnDel = styledButton("Remove Selected", "#C00000");

        btnAdd.setOnAction(e -> {
            String id    = tfId.getText().trim();
            String name  = tfName.getText().trim();
            String email = tfEmail.getText().trim();
            String phone = tfPhone.getText().trim();
            if (id.isEmpty() || name.isEmpty()) {
                showStatus("Member ID and Name are required.", "red");
                return;
            }
            library.registerMember(new Member(id, name,
                    email.isEmpty() ? "N/A" : email,
                    phone.isEmpty() ? "N/A" : phone));
            refreshTable();
            showStatus("Member registered: " + name, "green");
            tfId.clear(); tfName.clear(); tfEmail.clear(); tfPhone.clear();
        });

        btnDel.setOnAction(e -> {
            Member selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) { showStatus("Select a member to remove.", "red"); return; }
            library.removeMember(selected.getMemberId());
            refreshTable();
            showStatus("Member removed: " + selected.getName(), "green");
        });

        HBox buttons = new HBox(10, btnAdd, btnDel);
        buttons.setPadding(new Insets(4, 12, 0, 12));

        VBox formContent = new VBox(8, grid, buttons);
        TitledPane pane = new TitledPane("+ Register New Member", formContent);
        pane.setExpanded(false);
        pane.setStyle("-fx-font-weight: bold; -fx-text-fill: #1B3A6B;");
        return pane;
    }

    private HBox buildStats() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(statLabel("Total Members: " + library.getTotalMembers(), "#1B3A6B"));
        return box;
    }

    private void refreshTable() {
        memberData.setAll(library.getAllMembers());
        tableView.refresh();
    }

    private void showStatus(String msg, String color) {
        statusLabel.setText(msg);
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + color + ";");
    }

    private <T> TableColumn<Member,T> col(String name, String prop, int w) {
        TableColumn<Member,T> c = new TableColumn<>(name);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }
    private TextField field(String p) {
        TextField tf = new TextField(); tf.setPromptText(p); tf.setPrefWidth(160); return tf;
    }
    private Label label(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;"); return l;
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
