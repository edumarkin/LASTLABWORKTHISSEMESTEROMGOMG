package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class AuthorsManager extends Application {

    private TableView<Author> tableView  = new TableView<>();
    private TextField         firstField = new TextField();
    private TextField         lastField  = new TextField();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        TableColumn<Author, Integer> idColumn = new TableColumn<>("AuthorID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("authorID"));

        TableColumn<Author, String> firstColumn = new TableColumn<>("FirstName");
        firstColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Author, String> lastColumn = new TableColumn<>("LastName");
        lastColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        tableView.getColumns().addAll(idColumn, firstColumn, lastColumn);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        firstField.setPromptText("First name");
        lastField.setPromptText("Last name");

        Button addButton    = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        addButton.setOnAction(event -> handleAdd());
        updateButton.setOnAction(event -> handleUpdate());
        deleteButton.setOnAction(event -> handleDelete());

        HBox controls = new HBox(10, firstField, lastField,
                addButton, updateButton, deleteButton);

        VBox root = new VBox(10, tableView, controls);
        root.setPadding(new Insets(15));

        loadAuthors();

        Scene scene = new Scene(root, 550, 400);
        stage.setTitle("Authors Manager");
        stage.setScene(scene);
        stage.show();
    }

    private void loadAuthors() {

        List<Author> list = new ArrayList<>();

        String sql = "SELECT * FROM Authors";

        try (
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement prepared = connection.prepareStatement(sql);
                ResultSet results = prepared.executeQuery()
        ) {
            while (results.next()) {
                list.add(new Author(
                        results.getInt("AuthorID"),
                        results.getString("FirstName"),
                        results.getString("LastName")
                ));
            }
        } catch (SQLException error) {
            showAlert("Load failed: " + error.getMessage());
        }

        ObservableList<Author> data = FXCollections.observableArrayList(list);
        tableView.getItems().setAll(data);
    }

    private void handleAdd() {

        String first = firstField.getText().trim();
        String last  = lastField.getText().trim();

        if (first.isEmpty() || last.isEmpty()) {
            showAlert("Please fill in both fields before adding.");
            return;
        }

        String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";

        try (
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement prepared = connection.prepareStatement(sql)
        ) {
            prepared.setString(1, first);
            prepared.setString(2, last);
            prepared.executeUpdate();

            firstField.clear();
            lastField.clear();
            loadAuthors();

        } catch (SQLException error) {
            showAlert("Add failed: " + error.getMessage());
        }
    }

    private void handleUpdate() {

        Author selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select a row to update.");
            return;
        }

        String first = firstField.getText().trim();
        String last  = lastField.getText().trim();

        if (first.isEmpty() || last.isEmpty()) {
            showAlert("Please fill in both fields with the new values.");
            return;
        }

        String sql = "UPDATE Authors SET FirstName = ?, LastName = ? WHERE AuthorID = ?";

        try (
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement prepared = connection.prepareStatement(sql)
        ) {
            prepared.setString(1, first);
            prepared.setString(2, last);
            prepared.setInt(3, selected.getAuthorID());
            prepared.executeUpdate();

            firstField.clear();
            lastField.clear();
            loadAuthors();

        } catch (SQLException error) {
            showAlert("Update failed: " + error.getMessage());
        }
    }

    private void handleDelete() {

        Author selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select a row to delete.");
            return;
        }

        String sql = "DELETE FROM Authors WHERE AuthorID = ?";

        try (
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement prepared = connection.prepareStatement(sql)
        ) {
            prepared.setInt(1, selected.getAuthorID());
            prepared.executeUpdate();

            loadAuthors();

        } catch (SQLException error) {
            showAlert("Delete failed: " + error.getMessage());
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.showAndWait();
    }
}