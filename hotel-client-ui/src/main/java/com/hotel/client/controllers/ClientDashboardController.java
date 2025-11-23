package com.hotel.client.controllers;

import com.hotel.client.utils.ServiceManager;
import com.hotel.client.utils.SessionManager;
import com.hotel.entities.Chambre;
import com.hotel.entities.Client;
import com.hotel.entities.Reservation;
import com.hotel.enums.TypeChambre;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class ClientDashboardController {
    private Stage stage;
    private DatePicker dateArriveePicker;
    private DatePicker dateDepartPicker;
    private ListView<ChambreItem> resultListView;

    // Classe interne pour stocker chambre + info
    private static class ChambreItem {
        Chambre chambre;
        String display;

        ChambreItem(Chambre chambre) {
            this.chambre = chambre;
            this.display = String.format("Chambre %s - %s - %.2f€/nuit - Étage %d",
                    chambre.getNumero(),
                    chambre.getType().getLibelle(),
                    chambre.getPrix(),
                    chambre.getEtage() != null ? chambre.getEtage() : 0);
        }

        @Override
        public String toString() {
            return display;
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        BorderPane root = new BorderPane();

        // Header
        HBox header = new HBox(20);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #3498db;");

        Label titleLabel = new Label("🏨 Espace Client - " +
                SessionManager.getUtilisateurConnecte().getUsername());
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button mesReservationsButton = new Button("Mes Réservations");
        mesReservationsButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        mesReservationsButton.setOnAction(e -> afficherMesReservations());

        Button logoutButton = new Button("Déconnexion");
        logoutButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            SessionManager.deconnecter();
            stage.close();
            LoginController controller = new LoginController();
            Stage loginStage = new Stage();
            controller.setStage(loginStage);
            controller.show();
        });

        header.getChildren().addAll(titleLabel, spacer, mesReservationsButton, logoutButton);
        root.setTop(header);

        // Content
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.TOP_CENTER);

        Label welcomeLabel = new Label("Bienvenue dans votre espace de réservation");
        welcomeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Formulaire de recherche
        GridPane searchForm = new GridPane();
        searchForm.setHgap(15);
        searchForm.setVgap(15);
        searchForm.setAlignment(Pos.CENTER);
        searchForm.setMaxWidth(600);
        searchForm.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 20; -fx-background-radius: 10;");

        Label dateArriveeLabel = new Label("Date d'arrivée:");
        dateArriveePicker = new DatePicker(LocalDate.now().plusDays(1));

        Label dateDepartLabel = new Label("Date de départ:");
        dateDepartPicker = new DatePicker(LocalDate.now().plusDays(2));

        Label typeLabel = new Label("Type de chambre:");
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().add("Toutes");
        for (TypeChambre type : TypeChambre.values()) {
            typeCombo.getItems().add(type.getLibelle());
        }
        typeCombo.setValue("Toutes");

        Label personnesLabel = new Label("Nombre de personnes:");
        Spinner<Integer> personnesSpinner = new Spinner<>(1, 10, 1);

        searchForm.add(dateArriveeLabel, 0, 0);
        searchForm.add(dateArriveePicker, 1, 0);
        searchForm.add(dateDepartLabel, 0, 1);
        searchForm.add(dateDepartPicker, 1, 1);
        searchForm.add(typeLabel, 0, 2);
        searchForm.add(typeCombo, 1, 2);
        searchForm.add(personnesLabel, 0, 3);
        searchForm.add(personnesSpinner, 1, 3);

        Button rechercherButton = new Button("🔍 Rechercher chambres disponibles");
        rechercherButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 30;");

        // Liste des résultats avec ChambreItem
        resultListView = new ListView<>();
        resultListView.setPrefHeight(250);
        resultListView.setVisible(false);

        // Bouton réserver
        Button reserverButton = new Button("✓ Réserver la chambre sélectionnée");
        reserverButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 30;");
        reserverButton.setVisible(false);
        reserverButton.setOnAction(e -> {
            ChambreItem selectedItem = resultListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                confirmerReservation(selectedItem.chambre, dateArriveePicker.getValue(),
                        dateDepartPicker.getValue(), personnesSpinner.getValue());
            } else {
                showAlert("Erreur", "Veuillez sélectionner une chambre", Alert.AlertType.WARNING);
            }
        });

        rechercherButton.setOnAction(e -> {
            try {
                LocalDate dateArrivee = dateArriveePicker.getValue();
                LocalDate dateDepart = dateDepartPicker.getValue();

                if (dateArrivee == null || dateDepart == null) {
                    showAlert("Erreur", "Veuillez sélectionner les dates", Alert.AlertType.WARNING);
                    return;
                }

                if (dateArrivee.isBefore(LocalDate.now())) {
                    showAlert("Erreur", "La date d'arrivée ne peut pas être dans le passé",
                            Alert.AlertType.WARNING);
                    return;
                }

                if (dateArrivee.isAfter(dateDepart) || dateArrivee.isEqual(dateDepart)) {
                    showAlert("Erreur", "La date de départ doit être après la date d'arrivée",
                            Alert.AlertType.WARNING);
                    return;
                }

                List<Chambre> chambres = ServiceManager.getChambreService()
                        .getChambresDisponiblesPourPeriode(dateArrivee, dateDepart);

                if (chambres.isEmpty()) {
                    showAlert("Information", "Aucune chambre disponible pour ces dates",
                            Alert.AlertType.INFORMATION);
                    resultListView.setVisible(false);
                    reserverButton.setVisible(false);
                } else {
                    resultListView.getItems().clear();
                    for (Chambre chambre : chambres) {
                        resultListView.getItems().add(new ChambreItem(chambre));
                    }
                    resultListView.setVisible(true);
                    reserverButton.setVisible(true);

                    long nuits = java.time.temporal.ChronoUnit.DAYS.between(dateArrivee, dateDepart);
                    showAlert("Succès",
                            chambres.size() + " chambre(s) disponible(s)\n" +
                                    "Durée du séjour : " + nuits + " nuit(s)",
                            Alert.AlertType.INFORMATION);
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Erreur lors de la recherche: " + ex.getMessage(),
                        Alert.AlertType.ERROR);
                ex.printStackTrace();
            }
        });

        content.getChildren().addAll(welcomeLabel, searchForm, rechercherButton,
                resultListView, reserverButton);

        root.setCenter(content);

        Scene scene = new Scene(root, 800, 700);
        stage.setTitle("Espace Client - Système Hôtel");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            SessionManager.deconnecter();
        });
    }

    private void confirmerReservation(Chambre chambre, LocalDate dateArrivee,
                                      LocalDate dateDepart, int nombrePersonnes) {
        try {
            // Récupérer le client associé à l'utilisateur
            Client client = trouverClientParUtilisateur();

            if (client == null) {
                showAlert("Erreur",
                        "Impossible de trouver votre profil client.\n" +
                                "Veuillez contacter l'administration.",
                        Alert.AlertType.ERROR);
                return;
            }

            // Créer la réservation
            Reservation reservation = new Reservation(client, chambre, dateArrivee,
                    dateDepart, nombrePersonnes);

            // Demander confirmation
            long nuits = java.time.temporal.ChronoUnit.DAYS.between(dateArrivee, dateDepart);
            double montantTotal = nuits * chambre.getPrix();

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirmer la réservation");
            confirmAlert.setHeaderText("Récapitulatif de votre réservation");
            confirmAlert.setContentText(
                    "Chambre : " + chambre.getNumero() + " (" + chambre.getType().getLibelle() + ")\n" +
                            "Date d'arrivée : " + dateArrivee + "\n" +
                            "Date de départ : " + dateDepart + "\n" +
                            "Nombre de nuits : " + nuits + "\n" +
                            "Nombre de personnes : " + nombrePersonnes + "\n" +
                            "Prix par nuit : " + String.format("%.2f €", chambre.getPrix()) + "\n" +
                            "MONTANT TOTAL : " + String.format("%.2f €", montantTotal) + "\n\n" +
                            "Confirmer cette réservation ?"
            );

            ButtonType confirmer = new ButtonType("Confirmer", ButtonBar.ButtonData.OK_DONE);
            ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
            confirmAlert.getButtonTypes().setAll(confirmer, annuler);

            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == confirmer) {
                    try {
                        Reservation saved = ServiceManager.getReservationService()
                                .creerReservation(reservation);

                        showAlert("Succès",
                                "Réservation créée avec succès !\n\n" +
                                        "Numéro de réservation : " + saved.getId() + "\n" +
                                        "Statut : En attente de confirmation\n\n" +
                                        "Vous recevrez une confirmation par email.",
                                Alert.AlertType.INFORMATION);

                        // Masquer les résultats
                        resultListView.setVisible(false);
                        resultListView.getItems().clear();

                    } catch (Exception ex) {
                        showAlert("Erreur",
                                "Erreur lors de la création de la réservation:\n" + ex.getMessage(),
                                Alert.AlertType.ERROR);
                        ex.printStackTrace();
                    }
                }
            });

        } catch (Exception e) {
            showAlert("Erreur", "Erreur : " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private Client trouverClientParUtilisateur() {
        try {
            // Rechercher le client par email qui correspond au username
            // (C'est une simplification, dans un vrai système il faudrait une meilleure liaison)
            List<Client> clients = ServiceManager.getClientService().getAllClients();
            String username = SessionManager.getUtilisateurConnecte().getUsername();

            // Chercher par email ou créer un client par défaut
            for (Client c : clients) {
                if (c.getEmail().toLowerCase().contains(username.toLowerCase())) {
                    return c;
                }
            }

            // Si pas trouvé, créer un client temporaire avec les infos de base
            Client newClient = new Client();
            newClient.setNom(username);
            newClient.setPrenom("Client");
            newClient.setEmail(username + "@hotel.com");
            newClient.setTelephone("0600000000");

            return ServiceManager.getClientService().ajouterClient(newClient);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void afficherMesReservations() {
        try {
            Client client = trouverClientParUtilisateur();
            if (client == null) {
                showAlert("Erreur", "Impossible de récupérer vos informations",
                        Alert.AlertType.ERROR);
                return;
            }

            List<Reservation> reservations = ServiceManager.getReservationService()
                    .getReservationsParClient(client.getId());

            if (reservations.isEmpty()) {
                showAlert("Information", "Vous n'avez aucune réservation",
                        Alert.AlertType.INFORMATION);
                return;
            }

            // Créer une fenêtre popup
            Stage popupStage = new Stage();
            VBox content = new VBox(10);
            content.setPadding(new Insets(20));

            Label title = new Label("Mes Réservations (" + reservations.size() + ")");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            ListView<String> listView = new ListView<>();
            for (Reservation r : reservations) {
                String item = String.format(
                        "Réservation #%d - Chambre %s - Du %s au %s - %s - %.2f€",
                        r.getId(),
                        r.getChambre().getNumero(),
                        r.getDateArrivee(),
                        r.getDateDepart(),
                        r.getStatut().getLibelle(),
                        r.getMontantTotal()
                );
                listView.getItems().add(item);
            }

            Button fermerButton = new Button("Fermer");
            fermerButton.setOnAction(e -> popupStage.close());

            content.getChildren().addAll(title, listView, fermerButton);

            Scene scene = new Scene(content, 600, 400);
            popupStage.setTitle("Mes Réservations");
            popupStage.setScene(scene);
            popupStage.show();

        } catch (Exception e) {
            showAlert("Erreur", "Erreur : " + e.getMessage(), Alert.AlertType.ERROR);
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