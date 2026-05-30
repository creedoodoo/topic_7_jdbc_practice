package com.studentcrud;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

/**
 * Controller for the Student Record Management System.
 * Handles all CRUD operations and UI interactions.
 */
public class Controller {

    @FXML private TextField txtName;
    @FXML private TextField txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;

    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, String> colYear;

    @FXML private Label lblStatus;

    private final ObservableList<Student> list = FXCollections.observableArrayList();
    private Connection conn;
    private int selectedId = -1;

    /**
     * Called automatically by JavaFX after the FXML is loaded.
     * Initializes the database connection, populates the ChoiceBox, binds table columns, and loads data.
     */
    @FXML
    public void initialize() {
        conn = DBConnection.connect();

        if (conn == null) {
            setStatus("Database connection failed! Check your .env file.", true);
            showAlert(Alert.AlertType.ERROR, "Connection Error",
                    "Failed to connect to the Supabase database.\n\n" +
                    "Please check:\n" +
                    "1. Your .env file exists and has correct credentials\n" +
                    "2. Your Supabase project is active\n" +
                    "3. Your internet connection is working");
            return;
        }

        setStatus("Connected to Supabase PostgreSQL", false);

        // Load Year Level enum values into ChoiceBox
        cbYear.getItems().setAll(YearLevel.values());

        // Bind TableView columns to Student properties
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());

        // Load all student records
        loadData();

        // Row click event — populate input fields with selected student's data
        table.setOnMouseClicked(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                selectedId = s.getId();
                txtName.setText(s.getName());
                txtCourse.setText(s.getCourse());

                // Convert the stored String back to the matching YearLevel enum
                for (YearLevel y : YearLevel.values()) {
                    if (y.toString().equals(s.getYearLevel())) {
                        cbYear.setValue(y);
                        break;
                    }
                }
            }
        });
    }

    /**
     * Loads all student records from the database into the TableView.
     */
    private void loadData() {
        list.clear();
        try {
            String query = "SELECT * FROM students ORDER BY id ASC";
            ResultSet rs = conn.createStatement().executeQuery(query);

            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year_level")
                ));
            }
            table.setItems(list);

        } catch (Exception e) {
            setStatus("Error loading data: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    /**
     * INSERT — Adds a new student record to the database.
     */
    @FXML
    private void addStudent() {
        if (!validateInput()) return;

        try {
            String query = "INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());

            pst.executeUpdate();
            loadData();
            clearFields();
            setStatus("Student added successfully!", false);

        } catch (Exception e) {
            setStatus("Error adding student: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    /**
     * UPDATE — Updates the selected student record in the database.
     */
    @FXML
    private void updateStudent() {
        if (selectedId == -1) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a student from the table to update.");
            return;
        }
        if (!validateInput()) return;

        try {
            String query = "UPDATE students SET name=?, course=?, year_level=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());
            pst.setInt(4, selectedId);

            pst.executeUpdate();
            loadData();
            clearFields();
            setStatus("Student updated successfully!", false);

        } catch (Exception e) {
            setStatus("Error updating student: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    /**
     * DELETE — Deletes the selected student record from the database.
     * Shows a confirmation dialog before deleting.
     */
    @FXML
    private void deleteStudent() {
        if (selectedId == -1) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a student from the table to delete.");
            return;
        }

        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Student Record");
        confirm.setContentText("Are you sure you want to delete this student record? This action cannot be undone.");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                String query = "DELETE FROM students WHERE id=?";
                PreparedStatement pst = conn.prepareStatement(query);

                pst.setInt(1, selectedId);
                pst.executeUpdate();

                loadData();
                clearFields();
                setStatus("Student deleted successfully!", false);

            } catch (Exception e) {
                setStatus("Error deleting student: " + e.getMessage(), true);
                e.printStackTrace();
            }
        }
    }

    /**
     * Clears all input fields and resets the selection.
     */
    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        selectedId = -1;
        table.getSelectionModel().clearSelection();
    }

    /**
     * Validates that all input fields are filled in.
     * Shows an alert if validation fails.
     *
     * @return true if all fields are valid, false otherwise
     */
    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();

        if (txtName.getText() == null || txtName.getText().trim().isEmpty()) {
            errors.append("- Name field cannot be empty\n");
        }
        if (txtCourse.getText() == null || txtCourse.getText().trim().isEmpty()) {
            errors.append("- Course field cannot be empty\n");
        }
        if (cbYear.getValue() == null) {
            errors.append("- Please select a Year Level\n");
        }

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.WARNING, "Validation Error",
                    "Please fix the following:\n\n" + errors.toString());
            return false;
        }

        return true;
    }

    /**
     * Updates the status label at the bottom of the window.
     */
    private void setStatus(String message, boolean isError) {
        if (lblStatus != null) {
            lblStatus.setText(message);
            lblStatus.setStyle(isError
                    ? "-fx-text-fill: #c0392b; -fx-font-weight: bold;"
                    : "-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        }
    }

    /**
     * Shows an alert dialog.
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
