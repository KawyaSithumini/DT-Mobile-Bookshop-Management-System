package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Modality;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.UserDAO;
import lk.ijse.dtmobilebookshop.model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class UserController {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Integer> colUserId;

    @FXML
    private TableColumn<User, String> colUserName;

    @FXML
    private TableColumn<User, String> colEmail;

    @FXML
    private TableColumn<User, String> colRole;

    @FXML
    private TableColumn<User, String> colCreatedAt;

    @FXML
    private TextField userSearchField;

    @FXML
    private ComboBox<String> userRoleFilterComboBox;

    private UserDAO userDAO;
    
    private User loggedInUser;

    private ObservableList<User> allUsers =
            FXCollections.observableArrayList();

    private ObservableList<User> filteredUsers =
            FXCollections.observableArrayList();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {

        try {

            userDAO = new UserDAO();

            setupTable();

            userRoleFilterComboBox.setItems(
                    FXCollections.observableArrayList(
                            "All Roles",
                            "Admin",
                            "Manager",
                            "Cashier"
                    )
            );

            userRoleFilterComboBox.setValue("All Roles");

            loadUsers();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to connect to the database.");
        }
    }
    
    public boolean checkAdminAccess() {

        if (loggedInUser == null
                || !"Admin".equalsIgnoreCase(loggedInUser.getRole())) {

            showAlert(Alert.AlertType.ERROR,
                    "Access Denied",
                    "Only Admin can access User Management.");

            return false;
        }

        return true;
    }
    
    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
    }

 
    private void setupTable() {

        colUserId.setCellValueFactory(
                new PropertyValueFactory<>("userId"));

        colUserName.setCellValueFactory(
                new PropertyValueFactory<>("username"));

        colEmail.setCellValueFactory(
                new PropertyValueFactory<>("email"));

        colRole.setCellValueFactory(
                new PropertyValueFactory<>("role"));

        colCreatedAt.setCellValueFactory(cellData -> {

            User user = cellData.getValue();

            String date = user.getCreatedAt() != null
                    ? user.getCreatedAt().format(DATE_FORMAT)
                    : "-";

            return new SimpleStringProperty(date);
        });

        userTable.setItems(filteredUsers);
    }

   
    private void loadUsers() {

        try {

            List<User> users = userDAO.getAllUsers();

            allUsers.setAll(users);

            applyFilters();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Load Error",
                    "Unable to load users.");
        }
    }

   
    @FXML
    private void addUser(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddUser.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("Add New User");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            if (userTable.getScene() != null) {
                stage.initOwner(userTable.getScene().getWindow());
            }

            stage.showAndWait();

            loadUsers();

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Loading Error",
                    "Unable to open Add User form. Check AddUser.fxml.");
        }
    }

    
    @FXML
    private void searchUser(ActionEvent event) {

        applyFilters();
    }

   
    @FXML
    private void filterUsers(ActionEvent event) {

        applyFilters();
    }

   
    private void applyFilters() {

        String searchText = userSearchField.getText() == null
                ? ""
                : userSearchField.getText().trim().toLowerCase();

        String selectedRole = userRoleFilterComboBox.getValue();

        filteredUsers.clear();

        for (User user : allUsers) {

            boolean matchesSearch =
                    searchText.isEmpty()
                    || String.valueOf(user.getUserId()).contains(searchText)
                    || user.getUsername().toLowerCase().contains(searchText)
                    || (user.getEmail() != null
                        && user.getEmail().toLowerCase().contains(searchText))
                    || user.getRole().toLowerCase().contains(searchText);

            boolean matchesRole =
                    selectedRole == null
                    || selectedRole.equals("All Roles")
                    || user.getRole().equalsIgnoreCase(selectedRole);

            if (matchesSearch && matchesRole) {
                filteredUsers.add(user);
            }
        }
    }

   
    @FXML
    private void updateUser(ActionEvent event) {

        User selectedUser = userTable.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {

            showAlert(Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select a user to update.");

            return;
        }

        TextInputDialog usernameDialog =
                new TextInputDialog(selectedUser.getUsername());

        usernameDialog.setTitle("Update User");
        usernameDialog.setHeaderText("Update Username");
        usernameDialog.setContentText("Username:");

        Optional<String> usernameResult = usernameDialog.showAndWait();

        if (usernameResult.isEmpty()) {
            return;
        }

        String username = usernameResult.get().trim();

        if (username.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Username cannot be empty.");

            return;
        }

        TextInputDialog emailDialog =
                new TextInputDialog(selectedUser.getEmail());

        emailDialog.setTitle("Update User");
        emailDialog.setHeaderText("Update Email");
        emailDialog.setContentText("Email:");

        Optional<String> emailResult = emailDialog.showAndWait();

        if (emailResult.isEmpty()) {
            return;
        }

        String email = emailResult.get().trim();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            showAlert(Alert.AlertType.WARNING,
                    "Invalid Email",
                    "Please enter a valid email address.");

            return;
        }

        ChoiceDialog<String> roleDialog =
                new ChoiceDialog<>(
                        selectedUser.getRole(),
                        "Admin", "Manager", "Cashier"
                );

        roleDialog.setTitle("Update User");
        roleDialog.setHeaderText("Select User Role");
        roleDialog.setContentText("Role:");

        Optional<String> roleResult = roleDialog.showAndWait();

        if (roleResult.isEmpty()) {
            return;
        }

        try {

            User updatedUser = new User(
                    selectedUser.getUserId(),
                    username,
                    selectedUser.getPasswordHash(),
                    roleResult.get(),
                    email,
                    selectedUser.getCreatedAt()
            );

            boolean updated = userDAO.updateUser(updatedUser);

            if (updated) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "User updated successfully!");

                loadUsers();

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Update Failed",
                        "Unable to update user.");
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Error updating user: " + e.getMessage());
        }
    }

    
    @FXML
    private void deleteUser(ActionEvent event) {

        User selectedUser = userTable.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {

            showAlert(Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select a user to delete.");

            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);

        confirmAlert.setTitle("Delete User");
        confirmAlert.setHeaderText("Delete Selected User?");
        confirmAlert.setContentText(
                "Are you sure you want to delete user: "
                + selectedUser.getUsername() + "?"
        );

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                boolean deleted =
                        userDAO.deleteUser(selectedUser.getUserId());

                if (deleted) {

                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "User deleted successfully!");

                    loadUsers();

                } else {

                    showAlert(Alert.AlertType.ERROR,
                            "Delete Failed",
                            "Unable to delete user.");
                }

            } catch (SQLException e) {

                e.printStackTrace();

                showAlert(Alert.AlertType.ERROR,
                        "Database Error",
                        "Unable to delete this user. "
                        + "The user may be linked to another record.");
            }
        }
    }

   
    private void showAlert(Alert.AlertType type,
                           String title,
                           String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
