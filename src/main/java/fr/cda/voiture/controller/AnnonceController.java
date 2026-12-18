package fr.cda.voiture.controller;

import fr.cda.voiture.dao.DAOExceptions;
import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;
import fr.cda.voiture.service.AnnonceService;
import fr.cda.voiture.service.EnvoiMail;
import fr.cda.voiture.service.GeoService;
import fr.cda.voiture.service.PDFService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller de la fenêtre principale
 */
public class AnnonceController {

    @FXML
    private ComboBox<String> comboMarque;
    @FXML
    private ComboBox<String> comboModele;
    @FXML
    private ComboBox<String> comboVille;
    @FXML
    private CheckBox checkLeBonCoin;
    @FXML
    private CheckBox checkGuerCoet;
    @FXML
    private CheckBox checkDistinxion;   // ⚠ affiche "AutoScout24" mais lance le scraping de Distinxion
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
    private static final Logger LOGGER = Logger.getLogger(AnnonceController.class.getName());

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
        verifierChamps();

        String marque = comboMarque.getValue();
        if (marque == null) {
            return;
        }

        // Le chargement des modèles prend 1 à 2 secondes : on le fait dans un autre thread
        progressRecherche.setVisible(true);
        new Thread(() -> {
            List<String> modeles = annonceService.getModeles(marque);

            Platform.runLater(() -> {
                comboModele.getItems().setAll(modeles);
                progressRecherche.setVisible(false);
            });
        }).start();

    }

    /**
     * Active le bouton Rechercher seulement si tous les critères sont remplis.
     * Appelée à chaque modification d'un critère.
     */
    @FXML
    public void verifierChamps() {
        boolean marqueChoisie = comboMarque.getValue() != null;
        boolean modeleChoisi = comboModele.getValue() != null;
        boolean siteCoche = checkLeBonCoin.isSelected() || checkGuerCoet.isSelected() || checkDistinxion.isSelected();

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
        if (checkGuerCoet.isSelected()) {
            sites.add(Site.GUERCOET);
        }
        if (checkDistinxion.isSelected()) {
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
        comboVille.getEditor().clear();
        checkLeBonCoin.setSelected(false);
        checkGuerCoet.setSelected(false);
        checkDistinxion.setSelected(false);

        verifierChamps();
    }

    /**
     * Enregistre les résultats de la recherche dans un fichier PDF
     */
    @FXML
    public void onEnregistrerFichierClick() {
        if (tvAnnonce.getItems().isEmpty()) {
            afficherMessage("Aucun résultat à enregistrer : lancez d'abord une recherche.");
            return;
        }

        // Fenêtre "Enregistrer sous" : l'utilisateur choisit le nom et l'emplacement
        FileChooser fenetre = new FileChooser();
        fenetre.setTitle("Enregistrer les résultats");
        fenetre.setInitialFileName("recherche.pdf");
        fenetre.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier PDF", "*.pdf"));
        File fichier = fenetre.showSaveDialog(tvAnnonce.getScene().getWindow());

        // L'utilisateur a cliqué sur Annuler
        if (fichier == null) {
            return;
        }

        try {
            PDFService pdfService = new PDFService(fichier.getAbsolutePath());
            pdfService.exporterAnnoncesPDF(tvAnnonce.getItems());
            afficherMessage("Fichier enregistré : " + fichier.getAbsolutePath());
        } catch (IOException e) {
            afficherMessage("Erreur lors de l'enregistrement du fichier : " + e.getMessage());
        }
    }

    /**
     * Envoie les résultats de la recherche par email, dans un fichier PDF joint
     */
    @FXML
    public void onEnvoiCourrielClick() {
        if (tvAnnonce.getItems().isEmpty()) {
            afficherMessage("Aucun résultat à envoyer : lancez d'abord une recherche.");
            return;
        }

        // Fenêtre pop-up : l'utilisateur saisit l'adresse du destinataire
        TextInputDialog fenetre = new TextInputDialog();
        fenetre.setTitle("Envoi par courriel");
        fenetre.setHeaderText("Adresse email du destinataire :");
        String destinataire = fenetre.showAndWait().orElse("");

        // L'utilisateur a annulé ou n'a rien saisi
        if (destinataire.isBlank()) {
            return;
        }

        // Création du PDF
        String chemin = "recherche.pdf";
        try {
            PDFService pdfService = new PDFService(chemin);
            pdfService.exporterAnnoncesPDF(tvAnnonce.getItems());
        } catch (IOException e) {
            afficherMessage("Impossible de créer le fichier à joindre : " + e.getMessage());
            return;
        }

        // L'envoi prend quelques secondes : on le fait dans un autre thread
        Thread thread = new Thread(() -> {
            boolean ok = EnvoiMail.envoyer(destinataire, chemin);

            Platform.runLater(() -> {
                if (ok) {
                    afficherMessage("Email envoyé à " + destinataire);
                } else {
                    afficherMessage("Échec de l'envoi de l'email.");
                }
            });
        });
        thread.start();
    }

    @FXML
    public void onEnregistrerBddClick() {
        if (tvAnnonce.getItems().isEmpty()) {
            afficherMessage("Aucun résultat à enregistrer : lancez d'abord une recherche.");
            return;
        }

        try {
            int nombreAjoutees = annonceService.enregistrerEnBase(tvAnnonce.getItems());
            int dejaPresentes = tvAnnonce.getItems().size() - nombreAjoutees;
            afficherMessage(nombreAjoutees + " annonce(s) enregistrée(s), " + dejaPresentes + " déjà présente(s) en base.");
        } catch (DAOExceptions e) {
            afficherMessage("Erreur avec la base de données : " + e.getMessage());
        }
    }

    @FXML
    public void onParametresBddClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/cda/voiture/parametres-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage fenetre = new Stage();
            fenetre.setTitle("Paramètres - Base de données");
            fenetre.setScene(scene);

            // Fenêtre pop-up : on ne peut plus cliquer sur la fenêtre principale tant qu'elle est ouverte
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tvAnnonce.getScene().getWindow());
            fenetre.showAndWait();

        } catch (IOException e) {
            afficherMessage("Impossible d'ouvrir la fenêtre des paramètres : " + e.getMessage());
        }
    }

    /**
     * Ouvre l'annonce sur le site d'origine au double-clic
     */
    // Double-clic sur une ligne du tableau : ouvre l'annonce dans le navigateur
    @FXML
    private void onTableauClick(MouseEvent event) throws IOException, URISyntaxException {
        AnnonceVoiture annonce = tvAnnonce.getSelectionModel().getSelectedItem(); // Selection de l'annonce

        if (event.getClickCount() == 2 && annonce != null) {
            URI adresse = new URI(annonce.getUrlAnnonce()); // transforme le texte de l'adresse en une adresse web
            Desktop.getDesktop().browse(adresse); // on ouvre cette adresse dans le navigateur de l'ordinateur
        }
    }

    // Ouvre le mode d'emploi en PDF
    @FXML
    private void onModeEmploiClick() throws IOException {
        File modeEmploi = new File("ModeEmploiFindCar.pdf");

        if (modeEmploi.exists()) {
            Desktop.getDesktop().open(modeEmploi);
        } else {
            afficherMessage("Le mode d'emploi est introuvable.");
        }
    }

    private final GeoService geoService = new GeoService();

    @FXML
    private void onVilleSaisie() {
        String saisie = comboVille.getEditor().getText();
        new Thread(() -> {
            try {
                List<String> villes = geoService.rechercher(saisie);
                Platform.runLater(() -> {
                    comboVille.getItems().setAll(villes);
                    if (!villes.isEmpty()) {
                        comboVille.show();
                    }
                });
            } catch (IOException | URISyntaxException e) {
                LOGGER.log(Level.WARNING, "Villes impossibles à charger", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    /**
     * Ferme l'application.
     */
    @FXML
    public void onQuitterClick() {
        Platform.exit();
    }

    /**
     * Affiche une fenêtre d'information.
     * @param message le texte à afficher
     */
    private void afficherMessage(String message) {
        Alert alerte = new Alert(Alert.AlertType.INFORMATION);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}