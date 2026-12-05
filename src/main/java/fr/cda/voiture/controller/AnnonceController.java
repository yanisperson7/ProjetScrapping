package fr.cda.voiture.controller;

import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;
import fr.cda.voiture.service.AnnonceService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller de la fenêtre principale
 */
public class AnnonceController {

    @FXML
    private ComboBox<String> comboMarque;
    @FXML
    private ComboBox<String> comboModele;
    @FXML
    private TextField textFieldVilleCP;
    @FXML
    private CheckBox checkLeBonCoin;
    @FXML
    private CheckBox checkLaCentrale;
    @FXML
    private CheckBox checkAutoScout24;   // ⚠ affiche "AutoScout24" mais lance le scraping de Distinxion
    @FXML
    private Button btnRechercher;
    @FXML
    private ProgressBar progressRecherche;
    @FXML
    private MenuItem menuQuitter;


    @FXML
    private TableView<AnnonceVoiture> tvAnnonce;
    @FXML
    private TableColumn<AnnonceVoiture, String> tcModele;
    @FXML
    private TableColumn<AnnonceVoiture, String> tcEnergie;
    @FXML
    private TableColumn<AnnonceVoiture, Integer> tcKms;
    @FXML
    private TableColumn<AnnonceVoiture, Integer> tcPrix;
    @FXML
    private TableColumn<AnnonceVoiture, Integer> tcAnnee;
    @FXML
    private TableColumn<AnnonceVoiture, String> tcLieu;
    @FXML
    private TableColumn<AnnonceVoiture, String> tcTransmission;
    @FXML
    private TableColumn<AnnonceVoiture, String> tcPhoto;

    private AnnonceService annonceService = new AnnonceService();

    /**
     * Appelée automatiquement par JavaFX à l'ouverture de la fenêtre.
     */
    @FXML
    public void initialize() {
        // Chaque colonne affiche un attribut de l'annonce
        tcModele.setCellValueFactory(new PropertyValueFactory<>("modele"));
        tcEnergie.setCellValueFactory(new PropertyValueFactory<>("energie"));
        tcKms.setCellValueFactory(new PropertyValueFactory<>("kms"));
        tcPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        tcAnnee.setCellValueFactory(new PropertyValueFactory<>("annee"));
        tcLieu.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        tcTransmission.setCellValueFactory(new PropertyValueFactory<>("transmission"));
        tcPhoto.setCellValueFactory(new PropertyValueFactory<>("photo"));   // -> getPhoto() : une image

        // On remplit la liste des marques
        comboMarque.getItems().setAll(annonceService.getMarques());
    }

    /**
     * Quand l'utilisateur choisit une marque : on charge ses modèles.
     */
    @FXML
    public void onMarqueChange() {
        comboModele.getItems().clear();

        String marque = comboMarque.getValue();
        if (marque != null) {
            comboModele.getItems().setAll(annonceService.getModeles(marque));
        }

        verifierChamps();
    }

    /**
     * Active le bouton Rechercher seulement si tous les critères sont remplis.
     * Appelée à chaque modification d'un critère.
     */
    @FXML
    public void verifierChamps() {
        boolean marqueChoisie = comboMarque.getValue() != null;
        boolean modeleChoisi = comboModele.getValue() != null;
        boolean siteCoche = checkLeBonCoin.isSelected() || checkLaCentrale.isSelected() || checkAutoScout24.isSelected();

        // La ville n'est pas obligatoire : Distinxion n'indique pas le lieu des voitures
        boolean toutEstRempli = marqueChoisie && modeleChoisi && siteCoche;
        btnRechercher.setDisable(!toutEstRempli);
    }

    /**
     * Lance la recherche et affiche les annonces dans le tableau.
     */
    @FXML
    public void onRechercherClick() {
        String marque = comboMarque.getValue();
        String modele = comboModele.getValue();

        List<Site> sites = new ArrayList<>();
        if (checkLeBonCoin.isSelected()) {
            sites.add(Site.LEBONCOIN);
        }
        if (checkLaCentrale.isSelected()) {
            sites.add(Site.LACENTRALE);
        }
        if (checkAutoScout24.isSelected()) {
            sites.add(Site.DISTINXION);
        }

        progressRecherche.setVisible(true);

        // Le scraping prend quelques secondes
        // pour que la fenêtre ne se fige pas et que la barre de progression bouge
        new Thread(() -> {
            List<AnnonceVoiture> annonces = annonceService.rechercher(marque, modele, sites);

            // Seul le thread de JavaFX a le droit de modifier la fenêtre
            Platform.runLater(() -> {
                tvAnnonce.getItems().setAll(annonces);
                progressRecherche.setVisible(false);
            });
        }).start();
    }

    /**
     * Réinitialise tous les critères de recherche.
     */
    @FXML
    public void effacer() {
        comboMarque.getSelectionModel().clearSelection();
        comboModele.getSelectionModel().clearSelection();
        textFieldVilleCP.clear();
        checkLeBonCoin.setSelected(false);
        checkLaCentrale.setSelected(false);
        checkAutoScout24.setSelected(false);

        verifierChamps();
    }

    /**
     * Ferme l'application (menu Fichier > Quitter).
     */
    @FXML
    public void onQuitterClick() {
        Platform.exit();
    }
}