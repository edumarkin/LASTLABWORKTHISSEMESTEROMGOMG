package org.example;

import org.example.DatabaseUtil;
import org.example.AuthorBook;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TitlesBrowser extends Application {

    private TableView<AuthorBook> tableView     = new TableView<>();
    private TextField             searchField   = new TextField();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        TableColumn<AuthorBook, String> firstColumn = new TableColumn<>("First Name");
        firstColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<AuthorBook, String> lastColumn = new TableColumn<>("Last Name");
        lastColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<AuthorBook, String> isbnColumn = new TableColumn<>("ISBN");
        isbnColumn.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<AuthorBook, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setPrefWidth(230);

        tableView.getColumns().addAll(firstColumn, lastColumn, isbnColumn, titleColumn);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        searchField.setPromptText("Last-name prefix");

        Button searchButton = new Button("Search");

        searchButton.setOnAction(event -> {
            String text = searchField.getText().trim();

            if (text.isEmpty()) {
                loadData("%");
            } else {
                loadData(text + "%");
            }
        });

        HBox searchBar = new HBox(10, searchField, searchButton);
        searchBar.setPadding(new Insets(0, 0, 5, 0));

        VBox root = new VBox(10, searchBar, tableView);
        root.setPadding(new Insets(15));

        loadData("%");

        Scene scene = new Scene(root, 640, 400);
        stage.setTitle("Titles Browser");
        stage.setScene(scene);
        stage.show();
    }

    private void loadData(String pattern) {

        String sql =
                "SELECT a.FirstName, a.LastName, t.ISBN, t.Title " +
                        "FROM Authors a " +
                        "INNER JOIN AuthorISBN ai ON a.AuthorID = ai.AuthorID " +
                        "INNER JOIN Titles t      ON ai.ISBN    = t.ISBN " +
                        "WHERE a.LastName LIKE ? " +
                        "ORDER BY a.LastName, a.FirstName";

        List<AuthorBook> list = new ArrayList<>();

        try (
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement prepared = connection.prepareStatement(sql)
        ) {
            prepared.setString(1, pattern);

            ResultSet results = prepared.executeQuery();

            while (results.next()) {
                list.add(new AuthorBook(
                        results.getString("FirstName"),
                        results.getString("LastName"),
                        results.getString("ISBN"),
                        results.getString("Title")
                ));
            }

        } catch (SQLException error) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Query failed: " + error.getMessage(), ButtonType.OK);
            alert.showAndWait();
        }

        tableView.getItems().setAll(list);
    }
}