package com.hotel.client.controllers;

import com.hotel.client.utils.ServiceManager;
import com.hotel.client.utils.SessionManager;
import com.hotel.entities.Utilisateur;
import com.hotel.enums.RoleUtilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginController {
    private Stage stage;
    private TextField usernameField;
    private PasswordField passwordField;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("🏨 Système de Gestion d'Hôtel");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Connexion");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(15);
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setMaxWidth(400);

        Label usernameLabel = new Label("Nom d'utilisateur:");
        usernameField = new TextField();
        usernameField.setPromptText("Entrez votre nom d'utilisateur");
        usernameField.setPrefWidth(250);

        Label passwordLabel = new Label("Mot de passe:");
        passwordField = new PasswordField();
        passwordField.setPromptText("Entrez votre mot de passe");
        passwordField.setPrefWidth(250);

        formGrid.add(usernameLabel, 0, 0);
        formGrid.add(usernameField, 1, 0);
        formGrid.add(passwordLabel, 0, 1);
        formGrid.add(passwordField, 1, 1);

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button loginButton = new Button("Se connecter");
        loginButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 30;");
        loginButton.setOnAction(e -> handleLogin());

        Button inscriptionButton = new Button("S'inscrire");
        inscriptionButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 30;");
        inscriptionButton.setOnAction(e -> {
            stage.close();
            InscriptionController controller = new InscriptionController();
            Stage inscriptionStage = new Stage();
            controller.setStage(inscriptionStage);
            controller.show();
        });

        Button exitButton = new Button("Quitter");
        exitButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 30;");
        exitButton.setOnAction(e -> System.exit(0));

        buttonBox.getChildren().addAll(loginButton, inscriptionButton, exitButton);

        Label helpLabel = new Label("Comptes par défaut:\nAdmin: admin/admin123\nEmployé: employe/employe123");
        helpLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");
        helpLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        root.getChildren().addAll(titleLabel, subtitleLabel, formGrid, buttonBox, helpLabel);

        Scene scene = new Scene(root, 600, 500);
        stage.setTitle("Connexion - Système Hôtel");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        usernameField.requestFocus();
        passwordField.setOnAction(e -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs", Alert.AlertType.WARNING);
            return;
        }

        try {
            Utilisateur utilisateur = ServiceManager.getAuthenticationService()
                    .authentifier(username, password);

            if (utilisateur != null) {
                SessionManager.setUtilisateurConnecte(utilisateur);
                showAlert("Succès", "Bienvenue " + utilisateur.getUsername() + "!",
                        Alert.AlertType.INFORMATION);

                stage.close();
                openDashboard(utilisateur.getRole());
            } else {
                showAlert("Erreur", "Nom d'utilisateur ou mot de passe incorrect",
                        Alert.AlertType.ERROR);
                passwordField.clear();
            }
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la connexion: " + e.getMessage(),
                    Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void openDashboard(RoleUtilisateur role) {
        try {
            Stage dashboardStage = new Stage();

            if (role == RoleUtilisateur.ADMIN || role == RoleUtilisateur.EMPLOYE) {
                EmployeDashboardController controller = new EmployeDashboardController();
                controller.setStage(dashboardStage);
                controller.show();
            } else if (role == RoleUtilisateur.CLIENT) {
                ClientDashboardController controller = new ClientDashboardController();
                controller.setStage(dashboardStage);
                controller.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le tableau de bord", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}