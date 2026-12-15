package lk.ijse.dtmobilebookshop.controller;

import lk.ijse.dtmobilebookshop.db.DatabaseBackupService;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class BackupRestoreController {

    @FXML
    private Button backupBtn;

    @FXML
    private Button restoreBtn;

    private DatabaseBackupService backupService;

    @FXML
    public void initialize() {

        try {
            backupService = new DatabaseBackupService();

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to connect to the database.\n"
                    + e.getMessage()
            );
        }
    }


    @FXML
    private void backupDatabase() {

        if (backupService == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Backup Error",
                    "Database connection is not available."
            );
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Save Database Backup");

        fileChooser.setInitialFileName(
                "dt_mobile_bookshop_backup.sql"
        );

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "SQL Files",
                        "*.sql"
                )
        );

        Window window = backupBtn.getScene().getWindow();

        File selectedFile = fileChooser.showSaveDialog(window);

        if (selectedFile == null) {
            return;
        }

        if (!selectedFile.getName().toLowerCase().endsWith(".sql")) {
            selectedFile = new File(
                    selectedFile.getAbsolutePath() + ".sql"
            );
        }

        backupBtn.setDisable(true);

        try {

            backupService.backupDatabase(selectedFile);

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Backup Successful",
                    "Database backup created successfully!\n\n"
                    + selectedFile.getAbsolutePath()
            );

        } catch (IOException | InterruptedException e) {

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            showAlert(
                    Alert.AlertType.ERROR,
                    "Backup Failed",
                    e.getMessage()
            );

        } finally {
            backupBtn.setDisable(false);
        }
    }

 
    @FXML
    private void restoreDatabase() {

        if (backupService == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Restore Error",
                    "Database connection is not available."
            );
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select Database Backup");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "SQL Files",
                        "*.sql"
                )
        );

        Window window = restoreBtn.getScene().getWindow();

        File selectedFile = fileChooser.showOpenDialog(window);

        if (selectedFile == null) {
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Restore");

        confirmation.setHeaderText(
                "Restore Database?"
        );

        confirmation.setContentText(
                "Restoring this backup may replace existing data.\n"
                + "Create a backup of your current database first.\n\n"
                + "Are you sure you want to continue?"
        );

        if (confirmation.showAndWait().orElse(
                javafx.scene.control.ButtonType.CANCEL
        ) != javafx.scene.control.ButtonType.OK) {
            return;
        }

        restoreBtn.setDisable(true);

        try {

            backupService.restoreDatabase(selectedFile);

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Restore Successful",
                    "Database restored successfully!"
            );

        } catch (IOException | InterruptedException e) {

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            showAlert(
                    Alert.AlertType.ERROR,
                    "Restore Failed",
                    e.getMessage()
            );

        } finally {
            restoreBtn.setDisable(false);
        }
    }


    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
