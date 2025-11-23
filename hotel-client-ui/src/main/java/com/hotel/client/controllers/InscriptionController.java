package com.hotel.client.controllers;

import com.hotel.client.utils.ServiceManager;
import com.hotel.entities.Client;
import com.hotel.entities.Utilisateur;
import com.hotel.enums.RoleUtilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class InscriptionController {
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("🏨 Inscription Client");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Créez votre compte pour réserver");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");

        // Formulaire
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(12);
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setMaxWidth(500);
        formGrid.setStyle("-fx-background-color: white; -fx-padding: 25; -fx-background-radius: 10;");

        // Champs du formulaire
        TextField nomField = new TextField();
        nomField.setPromptText("Nom");
        nomField.setPrefWidth(200);

        TextField prenomField = new TextField();
        prenomField.setPromptText("Prénom");
        prenomField.setPrefWidth(200);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setPrefWidth(200);

        TextField telephoneField = new TextField();
        telephoneField.setPromptText("Téléphone");
        telephoneField.setPrefWidth(200);

        TextField adresseField = new TextField();
        adresseField.setPromptText("Adresse");
        adresseField.setPrefWidth(200);

        TextField villeField = new TextField();
        villeField.setPromptText("Ville");

        TextField codePostalField = new TextField();
        codePostalField.setPromptText("Code postal");

        TextField paysField = new TextField();
        paysField.setPromptText("Pays");
        paysField.setText("Maroc");

        TextField cinField = new TextField();
        cinField.setPromptText("CIN / Passeport");

        Separator separator1 = new Separator();
        separator1.setPrefWidth(400);

        Label compteLabel = new Label("Identifiants de connexion :");
        compteLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Nom d'utilisateur");
        usernameField.setPrefWidth(200);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setPrefWidth(200);

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirmer le mot de passe");
        confirmPasswordField.setPrefWidth(200);

        // Ajouter les champs au formulaire
        int row = 0;
        formGrid.add(new Label("Nom *:"), 0, row);
        formGrid.add(nomField, 1, row++);

        formGrid.add(new Label("Prénom *:"), 0, row);
        formGrid.add(prenomField, 1, row++);

        formGrid.add(new Label("Email *:"), 0, row);
        formGrid.add(emailField, 1, row++);

        formGrid.add(new Label("Téléphone *:"), 0, row);
        formGrid.add(telephoneField, 1, row++);

        formGrid.add(new Label("Adresse:"), 0, row);
        formGrid.add(adresseField, 1, row++);

        formGrid.add(new Label("Ville:"), 0, row);
        formGrid.add(villeField, 1, row++);

        formGrid.add(new Label("Code postal:"), 0, row);
        formGrid.add(codePostalField, 1, row++);

        formGrid.add(new Label("Pays:"), 0, row);
        formGrid.add(paysField, 1, row++);

        formGrid.add(new Label("CIN:"), 0, row);
        formGrid.add(cinField, 1, row++);

        formGrid.add(separator1, 0, row++, 2, 1);

        formGrid.add(compteLabel, 0, row++, 2, 1);

        formGrid.add(new Label("Nom d'utilisateur *:"), 0, row);
        formGrid.add(usernameField, 1, row++);

        formGrid.add(new Label("Mot de passe *:"), 0, row);
        formGrid.add(passwordField, 1, row++);

        formGrid.add(new Label("Confirmer mot de passe *:"), 0, row);
        formGrid.add(confirmPasswordField, 1, row++);

        // Boutons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button inscrireButton = new Button("S'inscrire");
        inscrireButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 40;");
        inscrireButton.setOnAction(e -> handleInscription(
                nomField, prenomField, emailField, telephoneField, adresseField,
                villeField, codePostalField, paysField, cinField,
                usernameField, passwordField, confirmPasswordField
        ));

        Button retourButton = new Button("Retour à la connexion");
        retourButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 40;");
        retourButton.setOnAction(e -> {
            stage.close();
            LoginController controller = new LoginController();
            Stage loginStage = new Stage();
            controller.setStage(loginStage);
            controller.show();
        });

        buttonBox.getChildren().addAll(inscrireButton, retourButton);

        Label noteLabel = new Label("* Champs obligatoires");
        noteLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 11px;");

        root.getChildren().addAll(titleLabel, subtitleLabel, formGrid, buttonBox, noteLabel);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #f0f0f0;");

        Scene scene = new Scene(scrollPane, 650, 750);
        stage.setTitle("Inscription - Système Hôtel");
        stage.setScene(scene);
        stage.show();
    }

    private void handleInscription(TextField nomField, TextField prenomField,
                                   TextField emailField, TextField telephoneField,
                                   TextField adresseField, TextField villeField,
                                   TextField codePostalField, TextField paysField,
                                   TextField cinField, TextField usernameField,
                                   PasswordField passwordField, PasswordField confirmPasswordField) {

        // Validation des champs obligatoires
        if (nomField.getText().trim().isEmpty() ||
                prenomField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                telephoneField.getText().trim().isEmpty() ||
                usernameField.getText().trim().isEmpty() ||
                passwordField.getText().isEmpty()) {

            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires (*)",
                    Alert.AlertType.WARNING);
            return;
        }

        // Validation de l'email
        String email = emailField.getText().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showAlert("Erreur", "Format d'email invalide", Alert.AlertType.WARNING);
            return;
        }

        // Validation des mots de passe
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (!password.equals(confirmPassword)) {
            showAlert("Erreur", "Les mots de passe ne correspondent pas",
                    Alert.AlertType.WARNING);
            passwordField.clear();
            confirmPasswordField.clear();
            return;
        }

        if (password.length() < 6) {
            showAlert("Erreur", "Le mot de passe doit contenir au moins 6 caractères",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            // Vérifier si le username existe déjà
            if (ServiceManager.getAuthenticationService().usernameExiste(usernameField.getText())) {
                showAlert("Erreur", "Ce nom d'utilisateur existe déjà", Alert.AlertType.ERROR);
                return;
            }

            // Vérifier si l'email existe déjà
            Client existingClient = ServiceManager.getClientService().getClientByEmail(email);
            if (existingClient != null) {
                showAlert("Erreur", "Cet email est déjà enregistré", Alert.AlertType.ERROR);
                return;
            }

            // Créer le client
            Client client = new Client(
                    nomField.getText().trim(),
                    prenomField.getText().trim(),
                    email,
                    telephoneField.getText().trim()
            );

            client.setAdresse(adresseField.getText().trim());
            client.setVille(villeField.getText().trim());
            client.setCodePostal(codePostalField.getText().trim());
            client.setPays(paysField.getText().trim());
            client.setCin(cinField.getText().trim());

            // Enregistrer le client
            Client savedClient = ServiceManager.getClientService().ajouterClient(client);

            // Créer l'utilisateur associé
            Utilisateur utilisateur = ServiceManager.getAuthenticationService()
                    .creerUtilisateur(usernameField.getText().trim(), password, RoleUtilisateur.CLIENT);

            // Note: Pour lier complètement le client et l'utilisateur, il faudrait
            // ajouter une méthode pour mettre à jour la relation, mais pour simplifier
            // on peut le faire plus tard

            showAlert("Succès",
                    "Votre compte a été créé avec succès !\n\n" +
                            "Username: " + usernameField.getText() + "\n" +
                            "Vous pouvez maintenant vous connecter.",
                    Alert.AlertType.INFORMATION);

            // Retourner à la page de connexion
            stage.close();
            LoginController controller = new LoginController();
            Stage loginStage = new Stage();
            controller.setStage(loginStage);
            controller.show();

        } catch (Exception e) {
            showAlert("Erreur",
                    "Erreur lors de l'inscription: " + e.getMessage(),
                    Alert.AlertType.ERROR);
            e.printStackTrace();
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
