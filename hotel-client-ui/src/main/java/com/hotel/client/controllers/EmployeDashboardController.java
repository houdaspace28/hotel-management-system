package com.hotel.client.controllers;

import com.hotel.client.utils.ServiceManager;
import com.hotel.client.utils.SessionManager;
import com.hotel.entities.*;
import com.hotel.enums.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class EmployeDashboardController {
    private Stage stage;
    private TabPane tabPane;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        BorderPane root = new BorderPane();

        HBox header = createHeader();
        root.setTop(header);

        tabPane = new TabPane();

        Tab chambresTab = new Tab("Chambres", createChambresView());
        chambresTab.setClosable(false);

        Tab reservationsTab = new Tab("Réservations", createReservationsView());
        reservationsTab.setClosable(false);

        Tab clientsTab = new Tab("Clients", createClientsView());
        clientsTab.setClosable(false);

        Tab paiementsTab = new Tab("Paiements", createPaiementsView());
        paiementsTab.setClosable(false);

        Tab rapportsTab = new Tab("Rapports", createRapportsView());
        rapportsTab.setClosable(false);

        // Ajouter tous les onglets de base
        tabPane.getTabs().addAll(chambresTab, reservationsTab, clientsTab, paiementsTab, rapportsTab);

        // SEULEMENT pour les admins - ajouter l'onglet Utilisateurs À LA FIN
        if (SessionManager.estAdmin()) {
            UserManagementController userMgmt = new UserManagementController();
            Tab usersTab = new Tab("👥 Utilisateurs", userMgmt.createUserManagementView());
            usersTab.setClosable(false);
            tabPane.getTabs().add(usersTab);
        }

        // ⚠️ LIGNE CRITIQUE : Ajouter le tabPane au centre du BorderPane
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1200, 700);
        stage.setTitle("Tableau de bord - " + SessionManager.getUtilisateurConnecte().getUsername());
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            SessionManager.deconnecter();
        });
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #2c3e50;");

        Label titleLabel = new Label("🏨 Gestion Hôtel - " +
                SessionManager.getUtilisateurConnecte().getUsername() +
                " (" + SessionManager.getUtilisateurConnecte().getRole().getLibelle() + ")");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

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

        header.getChildren().addAll(titleLabel, spacer, logoutButton);
        return header;
    }

    // ========== Vue Chambres ==========
    private VBox createChambresView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(15));

        Label title = new Label("Gestion des Chambres");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableView<Chambre> tableView = new TableView<>();

        TableColumn<Chambre, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Chambre, String> numeroCol = new TableColumn<>("Numéro");
        numeroCol.setCellValueFactory(new PropertyValueFactory<>("numero"));
        numeroCol.setPrefWidth(80);

        TableColumn<Chambre, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(150);

        TableColumn<Chambre, Double> prixCol = new TableColumn<>("Prix");
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        prixCol.setPrefWidth(100);

        TableColumn<Chambre, Boolean> disponibleCol = new TableColumn<>("En service");
        disponibleCol.setCellValueFactory(new PropertyValueFactory<>("disponible"));
        disponibleCol.setPrefWidth(100);

        // ⭐ NOUVELLE COLONNE : Prochaine Réservation
        TableColumn<Chambre, String> reservationsCol = new TableColumn<>("Prochaine Réservation");
        reservationsCol.setCellValueFactory(data -> {
            try {
                // Récupérer les réservations de cette chambre
                List<Reservation> reservations = ServiceManager.getReservationService()
                        .getReservationsParChambre(data.getValue().getId());

                // Filtrer les réservations futures non annulées
                LocalDate aujourd = LocalDate.now();
                Reservation prochaine = null;

                for (Reservation r : reservations) {
                    if (r.getStatut() != StatutReservation.ANNULEE &&
                            r.getDateDepart().isAfter(aujourd)) {
                        if (prochaine == null ||
                                r.getDateArrivee().isBefore(prochaine.getDateArrivee())) {
                            prochaine = r;
                        }
                    }
                }

                if (prochaine != null) {
                    return new javafx.beans.property.SimpleStringProperty(
                            prochaine.getDateArrivee() + " → " + prochaine.getDateDepart());
                } else {
                    return new javafx.beans.property.SimpleStringProperty("Aucune");
                }
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("Erreur");
            }
        });
        reservationsCol.setPrefWidth(200);

        // Ajouter toutes les colonnes
        tableView.getColumns().addAll(idCol, numeroCol, typeCol, prixCol, disponibleCol, reservationsCol);

        // Bouton Actualiser
        Button refreshButton = new Button("🔄 Actualiser");
        refreshButton.setOnAction(e -> {
            try {
                List<Chambre> chambres = ServiceManager.getChambreService().getAllChambres();
                tableView.setItems(FXCollections.observableArrayList(chambres));
            } catch (Exception ex) {
                showAlert("Erreur", "Impossible de charger les chambres: " + ex.getMessage());
            }
        });

        // Bouton Ajouter
        Button addButton = new Button("➕ Ajouter Chambre");
        addButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        addButton.setOnAction(e -> showAddChambreDialog(tableView));

        // ⭐ NOUVEAU BOUTON : Mettre hors service
        Button horsServiceButton = new Button("🔧 Mettre hors service");
        horsServiceButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        horsServiceButton.setOnAction(e -> {
            Chambre selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Erreur", "Veuillez sélectionner une chambre");
                return;
            }

            if (!selected.getDisponible()) {
                showAlert("Information", "Cette chambre est déjà hors service");
                return;
            }

            try {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirmation");
                confirm.setHeaderText("Mettre la chambre hors service ?");
                confirm.setContentText(
                        "Chambre " + selected.getNumero() + "\n\n" +
                                "Cette chambre ne sera plus proposée aux clients.\n" +
                                "Utilisez cette fonction pour les rénovations ou la maintenance.\n\n" +
                                "⚠️ Cela n'affecte pas les réservations existantes."
                );

                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        try {
                            ServiceManager.getChambreService()
                                    .mettreAJourDisponibilite(selected.getId(), false);
                            showAlert("Succès", "Chambre " + selected.getNumero() + " mise hors service");
                            refreshButton.fire();
                        } catch (Exception ex) {
                            showAlert("Erreur", "Erreur: " + ex.getMessage());
                        }
                    }
                });
            } catch (Exception ex) {
                showAlert("Erreur", ex.getMessage());
            }
        });

        // ⭐ NOUVEAU BOUTON : Remettre en service
        Button remettreDispo = new Button("✅ Remettre en service");
        remettreDispo.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        remettreDispo.setOnAction(e -> {
            Chambre selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Erreur", "Veuillez sélectionner une chambre");
                return;
            }

            if (selected.getDisponible()) {
                showAlert("Information", "Cette chambre est déjà en service");
                return;
            }

            try {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirmation");
                confirm.setHeaderText("Remettre la chambre en service ?");
                confirm.setContentText(
                        "Chambre " + selected.getNumero() + "\n\n" +
                                "Cette chambre sera à nouveau disponible pour les réservations."
                );

                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        try {
                            ServiceManager.getChambreService()
                                    .mettreAJourDisponibilite(selected.getId(), true);
                            showAlert("Succès", "Chambre " + selected.getNumero() + " remise en service");
                            refreshButton.fire();
                        } catch (Exception ex) {
                            showAlert("Erreur", "Erreur: " + ex.getMessage());
                        }
                    }
                });
            } catch (Exception ex) {
                showAlert("Erreur", ex.getMessage());
            }
        });

        // Ajouter tous les boutons
        HBox buttons = new HBox(10, refreshButton, addButton, horsServiceButton, remettreDispo);

        view.getChildren().addAll(title, buttons, tableView);

        refreshButton.fire();

        return view;
    }

    private void showAddChambreDialog(TableView<Chambre> tableView) {
        Dialog<Chambre> dialog = new Dialog<>();
        dialog.setTitle("Ajouter une chambre");
        dialog.setHeaderText("Nouvelle chambre");

        ButtonType saveButtonType = new ButtonType("Sauvegarder", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField numeroField = new TextField();
        numeroField.setPromptText("Numéro");
        ComboBox<TypeChambre> typeCombo = new ComboBox<>(FXCollections.observableArrayList(TypeChambre.values()));
        TextField prixField = new TextField();
        prixField.setPromptText("Prix");
        TextField etageField = new TextField();
        etageField.setPromptText("Étage");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Description");
        descArea.setPrefRowCount(3);

        grid.add(new Label("Numéro:"), 0, 0);
        grid.add(numeroField, 1, 0);
        grid.add(new Label("Type:"), 0, 1);
        grid.add(typeCombo, 1, 1);
        grid.add(new Label("Prix:"), 0, 2);
        grid.add(prixField, 1, 2);
        grid.add(new Label("Étage:"), 0, 3);
        grid.add(etageField, 1, 3);
        grid.add(new Label("Description:"), 0, 4);
        grid.add(descArea, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Chambre chambre = new Chambre();
                    chambre.setNumero(numeroField.getText());
                    chambre.setType(typeCombo.getValue());
                    chambre.setPrix(Double.parseDouble(prixField.getText()));
                    chambre.setEtage(Integer.parseInt(etageField.getText()));
                    chambre.setDescription(descArea.getText());
                    chambre.setDisponible(true);

                    Chambre saved = ServiceManager.getChambreService().ajouterChambre(chambre);
                    showAlert("Succès", "Chambre ajoutée avec succès!");

                    List<Chambre> chambres = ServiceManager.getChambreService().getAllChambres();
                    tableView.setItems(FXCollections.observableArrayList(chambres));

                    return saved;
                } catch (Exception e) {
                    showAlert("Erreur", "Erreur lors de l'ajout: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ========== Vue Réservations ==========
    private VBox createReservationsView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(15));

        Label title = new Label("Gestion des Réservations");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableView<Reservation> tableView = new TableView<>();

        TableColumn<Reservation, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Reservation, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getClient().getNomComplet()));

        TableColumn<Reservation, String> chambreCol = new TableColumn<>("Chambre");
        chambreCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getChambre().getNumero()));

        TableColumn<Reservation, LocalDate> arriveeCol = new TableColumn<>("Arrivée");
        arriveeCol.setCellValueFactory(new PropertyValueFactory<>("dateArrivee"));

        TableColumn<Reservation, LocalDate> departCol = new TableColumn<>("Départ");
        departCol.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));

        TableColumn<Reservation, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));

        TableColumn<Reservation, Double> montantCol = new TableColumn<>("Montant");
        montantCol.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));

        tableView.getColumns().addAll(idCol, clientCol, chambreCol, arriveeCol, departCol, statutCol, montantCol);

        Button refreshButton = new Button("Actualiser");
        refreshButton.setOnAction(e -> {
            try {
                List<Reservation> reservations = ServiceManager.getReservationService().getAllReservations();
                tableView.setItems(FXCollections.observableArrayList(reservations));
            } catch (Exception ex) {
                showAlert("Erreur", "Impossible de charger les réservations: " + ex.getMessage());
            }
        });

        Button confirmerButton = new Button("Confirmer");
        confirmerButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        confirmerButton.setOnAction(e -> {
            Reservation selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    ServiceManager.getReservationService().confirmerReservation(selected.getId());
                    showAlert("Succès", "Réservation confirmée!");
                    refreshButton.fire();
                } catch (Exception ex) {
                    showAlert("Erreur", ex.getMessage());
                }
            }
        });

        Button annulerButton = new Button("Annuler");
        annulerButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        annulerButton.setOnAction(e -> {
            Reservation selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    ServiceManager.getReservationService().annulerReservation(selected.getId());
                    showAlert("Succès", "Réservation annulée!");
                    refreshButton.fire();
                } catch (Exception ex) {
                    showAlert("Erreur", ex.getMessage());
                }
            }
        });

        HBox buttons = new HBox(10, refreshButton, confirmerButton, annulerButton);

        view.getChildren().addAll(title, buttons, tableView);
        refreshButton.fire();

        return view;
    }

    // ========== Vue Clients ==========
    private VBox createClientsView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(15));

        Label title = new Label("Gestion des Clients");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableView<Client> tableView = new TableView<>();

        TableColumn<Client, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Client, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Client, String> prenomCol = new TableColumn<>("Prénom");
        prenomCol.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        TableColumn<Client, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Client, String> telCol = new TableColumn<>("Téléphone");
        telCol.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        tableView.getColumns().addAll(idCol, nomCol, prenomCol, emailCol, telCol);

        Button refreshButton = new Button("Actualiser");
        refreshButton.setOnAction(e -> {
            try {
                List<Client> clients = ServiceManager.getClientService().getAllClients();
                tableView.setItems(FXCollections.observableArrayList(clients));
            } catch (Exception ex) {
                showAlert("Erreur", "Impossible de charger les clients: " + ex.getMessage());
            }
        });

        HBox buttons = new HBox(10, refreshButton);

        view.getChildren().addAll(title, buttons, tableView);
        refreshButton.fire();

        return view;
    }

    // ========== Vue Paiements ==========
    // ========== Vue Paiements ==========
    private VBox createPaiementsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));

        Label title = new Label("💰 Gestion des Paiements et Factures");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // ====== Section 1 : Statistiques Paiements ======
        HBox statsBox = new HBox(20);
        statsBox.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");

        VBox stat1 = createStatBox("💵 Total Encaissé", "0.00 €", "#27ae60");
        VBox stat2 = createStatBox("⏳ En Attente", "0.00 €", "#f39c12");
        VBox stat3 = createStatBox("📊 Nombre de Paiements", "0", "#3498db");

        statsBox.getChildren().addAll(stat1, stat2, stat3);
        HBox.setHgrow(stat1, Priority.ALWAYS);
        HBox.setHgrow(stat2, Priority.ALWAYS);
        HBox.setHgrow(stat3, Priority.ALWAYS);

        // ====== Section 2 : Tableau des Réservations ======
        Label reservationsLabel = new Label("📋 Réservations et Paiements");
        reservationsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TableView<Reservation> reservationsTable = new TableView<>();
        reservationsTable.setPrefHeight(300);

        TableColumn<Reservation, Integer> resaIdCol = new TableColumn<>("ID");
        resaIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        resaIdCol.setPrefWidth(50);

        TableColumn<Reservation, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getClient().getNomComplet()));
        clientCol.setPrefWidth(150);

        TableColumn<Reservation, String> chambreCol = new TableColumn<>("Chambre");
        chambreCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getChambre().getNumero()));
        chambreCol.setPrefWidth(80);

        TableColumn<Reservation, LocalDate> arriveeCol = new TableColumn<>("Arrivée");
        arriveeCol.setCellValueFactory(new PropertyValueFactory<>("dateArrivee"));
        arriveeCol.setPrefWidth(100);

        TableColumn<Reservation, LocalDate> departCol = new TableColumn<>("Départ");
        departCol.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));
        departCol.setPrefWidth(100);

        TableColumn<Reservation, Integer> nuitsCol = new TableColumn<>("Nuits");
        nuitsCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>((int)data.getValue().getNombreNuits()));
        nuitsCol.setPrefWidth(60);

        TableColumn<Reservation, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatut().getLibelle()));
        statutCol.setPrefWidth(120);

        TableColumn<Reservation, Double> montantCol = new TableColumn<>("Montant");
        montantCol.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        montantCol.setPrefWidth(100);

        reservationsTable.getColumns().addAll(resaIdCol, clientCol, chambreCol,
                arriveeCol, departCol, nuitsCol, statutCol, montantCol);

        // Boutons d'action
        HBox actionButtons = new HBox(10);

        Button refreshButton = new Button("🔄 Actualiser");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        Button voirFactureButton = new Button("📄 Voir la Facture");
        voirFactureButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        voirFactureButton.setOnAction(e -> {
            Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                afficherFacture(selected);
            } else {
                showAlert("Erreur", "Veuillez sélectionner une réservation");
            }
        });

        Button marquerPayeButton = new Button("✓ Marquer comme Payé");
        marquerPayeButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        marquerPayeButton.setOnAction(e -> {
            Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                marquerCommePaye(selected, refreshButton);
            } else {
                showAlert("Erreur", "Veuillez sélectionner une réservation");
            }
        });

        actionButtons.getChildren().addAll(refreshButton, voirFactureButton, marquerPayeButton);

        // Action du bouton Actualiser
        refreshButton.setOnAction(e -> {
            try {
                List<Reservation> reservations = ServiceManager.getReservationService().getAllReservations();
                reservationsTable.setItems(FXCollections.observableArrayList(reservations));

                // Mettre à jour les statistiques
                double totalEncaisse = 0;
                double enAttente = 0;
                int nombrePaiements = 0;

                for (Reservation r : reservations) {
                    if (r.getStatut() != StatutReservation.ANNULEE) {
                        if (r.getStatut() == StatutReservation.CONFIRMEE ||
                                r.getStatut() == StatutReservation.EN_COURS ||
                                r.getStatut() == StatutReservation.TERMINEE) {
                            totalEncaisse += r.getMontantTotal();
                            nombrePaiements++;
                        } else {
                            enAttente += r.getMontantTotal();
                        }
                    }
                }

                ((Label)((VBox)stat1).getChildren().get(1)).setText(String.format("%.2f €", totalEncaisse));
                ((Label)((VBox)stat2).getChildren().get(1)).setText(String.format("%.2f €", enAttente));
                ((Label)((VBox)stat3).getChildren().get(1)).setText(String.valueOf(nombrePaiements));

            } catch (Exception ex) {
                showAlert("Erreur", "Impossible de charger les réservations: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        view.getChildren().addAll(title, statsBox, new Separator(),
                reservationsLabel, actionButtons, reservationsTable);

        // Charger au démarrage
        refreshButton.fire();

        return view;
    }

    private VBox createStatBox(String titre, String valeur, String couleur) {
        VBox box = new VBox(5);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-border-color: " + couleur + "; -fx-border-width: 2; -fx-border-radius: 5;");

        Label titreLabel = new Label(titre);
        titreLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        Label valeurLabel = new Label(valeur);
        valeurLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");

        box.getChildren().addAll(titreLabel, valeurLabel);
        return box;
    }

    private void afficherFacture(Reservation reservation) {
        Stage factureStage = new Stage();
        factureStage.setTitle("Facture - Réservation #" + reservation.getId());

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: white;");

        // En-tête
        Label hotelLabel = new Label("🏨 HÔTEL ROYAL");
        hotelLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label factureLabel = new Label("FACTURE");
        factureLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        Label dateLabel = new Label("Date : " + LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #95a5a6;");

        Label numeroLabel = new Label("N° Réservation : " + reservation.getId());
        numeroLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Separator sep1 = new Separator();

        // Informations Client
        Label clientTitre = new Label("INFORMATIONS CLIENT");
        clientTitre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #34495e;");

        GridPane clientGrid = new GridPane();
        clientGrid.setHgap(10);
        clientGrid.setVgap(8);
        clientGrid.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");

        clientGrid.add(new Label("Nom :"), 0, 0);
        clientGrid.add(new Label(reservation.getClient().getNomComplet()), 1, 0);
        clientGrid.add(new Label("Email :"), 0, 1);
        clientGrid.add(new Label(reservation.getClient().getEmail()), 1, 1);
        clientGrid.add(new Label("Téléphone :"), 0, 2);
        clientGrid.add(new Label(reservation.getClient().getTelephone()), 1, 2);

        Separator sep2 = new Separator();

        // Détails de la réservation
        Label detailsTitre = new Label("DÉTAILS DE LA RÉSERVATION");
        detailsTitre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #34495e;");

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(10);
        detailsGrid.setVgap(8);
        detailsGrid.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");

        detailsGrid.add(new Label("Chambre :"), 0, 0);
        detailsGrid.add(new Label(reservation.getChambre().getNumero() + " - " +
                reservation.getChambre().getType().getLibelle()), 1, 0);
        detailsGrid.add(new Label("Date d'arrivée :"), 0, 1);
        detailsGrid.add(new Label(reservation.getDateArrivee().toString()), 1, 1);
        detailsGrid.add(new Label("Date de départ :"), 0, 2);
        detailsGrid.add(new Label(reservation.getDateDepart().toString()), 1, 2);
        detailsGrid.add(new Label("Nombre de nuits :"), 0, 3);
        detailsGrid.add(new Label(String.valueOf(reservation.getNombreNuits())), 1, 3);
        detailsGrid.add(new Label("Nombre de personnes :"), 0, 4);
        detailsGrid.add(new Label(String.valueOf(reservation.getNombrePersonnes())), 1, 4);

        Separator sep3 = new Separator();

        // Calcul
        Label calculTitre = new Label("CALCUL");
        calculTitre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #34495e;");

        GridPane calculGrid = new GridPane();
        calculGrid.setHgap(10);
        calculGrid.setVgap(8);
        calculGrid.setStyle("-fx-background-color: #fff3cd; -fx-padding: 15; -fx-background-radius: 5;");

        calculGrid.add(new Label("Prix par nuit :"), 0, 0);
        calculGrid.add(new Label(String.format("%.2f €", reservation.getChambre().getPrix())), 1, 0);
        calculGrid.add(new Label("× Nombre de nuits :"), 0, 1);
        calculGrid.add(new Label(String.valueOf(reservation.getNombreNuits())), 1, 1);

        Separator sep4 = new Separator();

        Label totalLabel = new Label("MONTANT TOTAL : " +
                String.format("%.2f €", reservation.getMontantTotal()));
        totalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-background-color: #d4edda; -fx-padding: 15; -fx-background-radius: 5;");

        Label statutLabel = new Label("Statut : " + reservation.getStatut().getLibelle());
        statutLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        Label merciLabel = new Label("Merci de votre visite !");
        merciLabel.setStyle("-fx-font-size: 14px; -fx-font-style: italic; -fx-text-fill: #95a5a6;");

        // Bouton Fermer
        Button fermerButton = new Button("Fermer");
        fermerButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 30;");
        fermerButton.setOnAction(e -> factureStage.close());

        root.getChildren().addAll(
                hotelLabel, factureLabel, dateLabel, numeroLabel, sep1,
                clientTitre, clientGrid, sep2,
                detailsTitre, detailsGrid, sep3,
                calculTitre, calculGrid, sep4,
                totalLabel, statutLabel, merciLabel, fermerButton
        );

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(scrollPane, 500, 700);
        factureStage.setScene(scene);
        factureStage.show();
    }

    private void marquerCommePaye(Reservation reservation, Button refreshButton) {
        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation");
            confirm.setHeaderText("Marquer comme payé ?");
            confirm.setContentText(
                    "Réservation #" + reservation.getId() + "\n" +
                            "Client : " + reservation.getClient().getNomComplet() + "\n" +
                            "Montant : " + String.format("%.2f €", reservation.getMontantTotal()) + "\n\n" +
                            "Cette action confirmera que le paiement a été reçu."
            );

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        // Créer ou récupérer le paiement
                        Paiement paiement = ServiceManager.getPaiementService()
                                .getPaiementParReservation(reservation.getId());

                        if (paiement == null) {
                            // Créer un nouveau paiement
                            paiement = new Paiement(reservation, reservation.getMontantTotal(), "Espèces");
                            paiement = ServiceManager.getPaiementService().creerPaiement(paiement);
                        }

                        // Traiter le paiement
                        boolean success = ServiceManager.getPaiementService()
                                .traiterPaiement(paiement.getId(), "Espèces");

                        if (success) {
                            // Confirmer la réservation
                            ServiceManager.getReservationService().confirmerReservation(reservation.getId());

                            showAlert("Succès", "Paiement enregistré avec succès !");
                            refreshButton.fire();
                        } else {
                            showAlert("Erreur", "Impossible de traiter le paiement");
                        }

                    } catch (Exception ex) {
                        showAlert("Erreur", "Erreur : " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            });

        } catch (Exception ex) {
            showAlert("Erreur", "Erreur : " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // ========== Vue Rapports ==========
    // ========== Vue Rapports ==========
    private VBox createRapportsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));

        Label title = new Label("📊 Rapports et Statistiques");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Sélection de période
        HBox periodeBox = new HBox(10);
        periodeBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        periodeBox.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");

        Label periodeLabel = new Label("📅 Période :");
        periodeLabel.setStyle("-fx-font-weight: bold;");

        DatePicker dateDebutPicker = new DatePicker(LocalDate.now().minusMonths(1));
        DatePicker dateFinPicker = new DatePicker(LocalDate.now());

        Button actualiserButton = new Button("🔄 Actualiser les statistiques");
        actualiserButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 13px;");

        periodeBox.getChildren().addAll(periodeLabel, new Label("Du:"), dateDebutPicker,
                new Label("Au:"), dateFinPicker, actualiserButton);

        // ====== Section 1 : Statistiques Générales ======
        Label statsGeneralesLabel = new Label("📈 Statistiques Générales");
        statsGeneralesLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(15);
        statsGrid.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        // Labels pour les statistiques
        Label[] statLabels = new Label[8];
        String[] statTitles = {
                "Nombre total de chambres:",
                "Chambres disponibles:",
                "Chambres occupées:",
                "Nombre de réservations:",
                "Réservations confirmées:",
                "Réservations en attente:",
                "Nombre total de clients:",
                "Revenus de la période:"
        };

        for (int i = 0; i < statLabels.length; i++) {
            Label titleLabel = new Label(statTitles[i]);
            titleLabel.setStyle("-fx-font-weight: bold;");
            statLabels[i] = new Label("0");
            statLabels[i].setStyle("-fx-font-size: 14px; -fx-text-fill: #2980b9;");

            statsGrid.add(titleLabel, 0, i);
            statsGrid.add(statLabels[i], 1, i);
        }

        // ====== Section 2 : Tableau des Réservations de la période ======
        Label reservationsLabel = new Label("📋 Réservations de la période");
        reservationsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TableView<Reservation> reservationsTable = new TableView<>();
        reservationsTable.setPrefHeight(250);

        TableColumn<Reservation, Integer> resaIdCol = new TableColumn<>("ID");
        resaIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        resaIdCol.setPrefWidth(50);

        TableColumn<Reservation, String> resaClientCol = new TableColumn<>("Client");
        resaClientCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getClient().getNomComplet()));
        resaClientCol.setPrefWidth(150);

        TableColumn<Reservation, String> resaChambreCol = new TableColumn<>("Chambre");
        resaChambreCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getChambre().getNumero()));
        resaChambreCol.setPrefWidth(80);

        TableColumn<Reservation, LocalDate> resaArriveeCol = new TableColumn<>("Arrivée");
        resaArriveeCol.setCellValueFactory(new PropertyValueFactory<>("dateArrivee"));
        resaArriveeCol.setPrefWidth(100);

        TableColumn<Reservation, LocalDate> resaDepartCol = new TableColumn<>("Départ");
        resaDepartCol.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));
        resaDepartCol.setPrefWidth(100);

        TableColumn<Reservation, Integer> resaNuitsCol = new TableColumn<>("Nuits");
        resaNuitsCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        (int)data.getValue().getNombreNuits()));
        resaNuitsCol.setPrefWidth(60);

        TableColumn<Reservation, String> resaStatutCol = new TableColumn<>("Statut");
        resaStatutCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatut().getLibelle()));
        resaStatutCol.setPrefWidth(120);

        TableColumn<Reservation, Double> resaMontantCol = new TableColumn<>("Montant");
        resaMontantCol.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        resaMontantCol.setPrefWidth(100);

        reservationsTable.getColumns().addAll(resaIdCol, resaClientCol, resaChambreCol,
                resaArriveeCol, resaDepartCol, resaNuitsCol, resaStatutCol, resaMontantCol);

        // ====== Section 3 : Top 5 Clients ======
        Label topClientsLabel = new Label("🏆 Top 5 Clients");
        topClientsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TableView<ClientStat> topClientsTable = new TableView<>();
        topClientsTable.setPrefHeight(200);

        TableColumn<ClientStat, String> clientNomCol = new TableColumn<>("Client");
        clientNomCol.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));
        clientNomCol.setPrefWidth(200);

        TableColumn<ClientStat, Integer> clientResaCol = new TableColumn<>("Réservations");
        clientResaCol.setCellValueFactory(new PropertyValueFactory<>("nombreReservations"));
        clientResaCol.setPrefWidth(120);

        TableColumn<ClientStat, Double> clientMontantCol = new TableColumn<>("Montant Total");
        clientMontantCol.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        clientMontantCol.setPrefWidth(150);

        topClientsTable.getColumns().addAll(clientNomCol, clientResaCol, clientMontantCol);

        // Action du bouton Actualiser
        actualiserButton.setOnAction(e -> {
            try {
                LocalDate dateDebut = dateDebutPicker.getValue();
                LocalDate dateFin = dateFinPicker.getValue();

                if (dateDebut == null || dateFin == null) {
                    showAlert("Erreur", "Veuillez sélectionner les dates");
                    return;
                }

                if (dateDebut.isAfter(dateFin)) {
                    showAlert("Erreur", "La date de début doit être avant la date de fin");
                    return;
                }

                // 1. Statistiques générales
                List<Chambre> chambres = ServiceManager.getChambreService().getAllChambres();
                long chambresDisponibles = chambres.stream().filter(Chambre::getDisponible).count();
                long chambresOccupees = chambres.size() - chambresDisponibles;

                List<Reservation> toutesReservations = ServiceManager.getReservationService()
                        .getReservationsPourPeriode(dateDebut, dateFin);

                long reservationsConfirmees = toutesReservations.stream()
                        .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE ||
                                r.getStatut() == StatutReservation.EN_COURS).count();

                long reservationsEnAttente = toutesReservations.stream()
                        .filter(r -> r.getStatut() == StatutReservation.EN_ATTENTE).count();

                List<Client> clients = ServiceManager.getClientService().getAllClients();

                double revenus = toutesReservations.stream()
                        .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                        .mapToDouble(Reservation::getMontantTotal)
                        .sum();

                // Mettre à jour les labels
                statLabels[0].setText(String.valueOf(chambres.size()));
                statLabels[1].setText(String.valueOf(chambresDisponibles));
                statLabels[2].setText(String.valueOf(chambresOccupees));
                statLabels[3].setText(String.valueOf(toutesReservations.size()));
                statLabels[4].setText(String.valueOf(reservationsConfirmees));
                statLabels[5].setText(String.valueOf(reservationsEnAttente));
                statLabels[6].setText(String.valueOf(clients.size()));
                statLabels[7].setText(String.format("%.2f €", revenus));

                // 2. Remplir le tableau des réservations
                reservationsTable.setItems(FXCollections.observableArrayList(toutesReservations));

                // 3. Calculer le top 5 des clients
                java.util.Map<Client, ClientStat> clientStats = new java.util.HashMap<>();

                for (Reservation r : toutesReservations) {
                    if (r.getStatut() != StatutReservation.ANNULEE) {
                        Client client = r.getClient();
                        ClientStat stat = clientStats.get(client);
                        if (stat == null) {
                            stat = new ClientStat(client.getNomComplet(), 0, 0.0);
                            clientStats.put(client, stat);
                        }
                        stat.setNombreReservations(stat.getNombreReservations() + 1);
                        stat.setMontantTotal(stat.getMontantTotal() + r.getMontantTotal());
                    }
                }

                List<ClientStat> topClients = new java.util.ArrayList<>(clientStats.values());
                topClients.sort((a, b) -> Integer.compare(b.getNombreReservations(), a.getNombreReservations()));

                if (topClients.size() > 5) {
                    topClients = topClients.subList(0, 5);
                }

                topClientsTable.setItems(FXCollections.observableArrayList(topClients));

                showAlert("Succès", "Statistiques actualisées avec succès!");

            } catch (Exception ex) {
                showAlert("Erreur", "Erreur lors de la génération des statistiques: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // Assembler la vue
        view.getChildren().addAll(
                title,
                periodeBox,
                new Separator(),
                statsGeneralesLabel,
                statsGrid,
                new Separator(),
                reservationsLabel,
                reservationsTable,
                new Separator(),
                topClientsLabel,
                topClientsTable
        );

        // Charger les stats au démarrage
        actualiserButton.fire();

        return view;
    }

    // Classe pour les statistiques des clients
    public static class ClientStat {
        private String nomComplet;
        private Integer nombreReservations;
        private Double montantTotal;

        public ClientStat(String nomComplet, Integer nombreReservations, Double montantTotal) {
            this.nomComplet = nomComplet;
            this.nombreReservations = nombreReservations;
            this.montantTotal = montantTotal;
        }

        public String getNomComplet() { return nomComplet; }
        public Integer getNombreReservations() { return nombreReservations; }
        public Double getMontantTotal() { return montantTotal; }

        public void setNombreReservations(Integer nombreReservations) {
            this.nombreReservations = nombreReservations;
        }

        public void setMontantTotal(Double montantTotal) {
            this.montantTotal = montantTotal;
        }
    }


    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}