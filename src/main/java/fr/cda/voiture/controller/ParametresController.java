package fr.cda.voiture.controller;

import fr.cda.voiture.model.ParametresBdd;
import fr.cda.voiture.service.ParametresService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller de la fenêtre Paramètres -> Base de données.
 */
public class ParametresController {

    @FXML
    private TextField textFieldHote;
    @FXML
    private TextField textFieldPort;
    @FXML
    private TextField textFieldBase;
    @FXML
    private TextField textFieldUtilisateur;
    @FXML
    private PasswordField passwordFieldMotDePasse;

    private ParametresService parametresService = new ParametresService();

    /**
     * À l'ouverture de la fenêtre : on déchiffre les paramètres enregistrés et on remplit les champs.
     */
    @FXML
    public void initialize() {
        try {
            ParametresBdd parametres = parametresService.charger();

            if (parametres != null) {
                textFieldHote.setText(parametres.getHote());
                textFieldPort.setText(parametres.getPort());
                textFieldBase.setText(parametres.getBase());
                textFieldUtilisateur.setText(parametres.getUtilisateur());
                passwordFieldMotDePasse.setText(parametres.getMotDePasse());
            }
        } catch (Exception e) {
            afficherMessage("Impossible de lire les paramètres enregistrés : " + e.getMessage());
        }
    }

    /**
     * Chiffre et enregistre les paramètres saisis, puis ferme la fenêtre.
     */
    @FXML
    public void onEnregistrerClick() {
        // Tous les champs sont obligatoires, sauf le mot de passe
        if (textFieldHote.getText().isEmpty() || textFieldPort.getText().isEmpty() || textFieldBase.getText().isEmpty() || textFieldUtilisateur.getText().isEmpty()) {
            afficherMessage("Veuillez remplir l'hôte, le port, la base et l'utilisateur.");
            return;
        }

        // Le port doit être un nombre
        if (!textFieldPort.getText().matches("[0-9]+")) {
            afficherMessage("Le port doit être un nombre");
            return;
        }

        ParametresBdd parametres = new ParametresBdd(
                textFieldHote.getText(),
                textFieldPort.getText(),
                textFieldBase.getText(),
                textFieldUtilisateur.getText(),
                passwordFieldMotDePasse.getText());

        try {
            parametresService.enregistrer(parametres);
            afficherMessage("Paramètres enregistrés.");
            fermer();
        } catch (Exception e) {
            afficherMessage("Erreur lors de l'enregistrement : " + e.getMessage());
        }
    }

    /**
     * Ferme la fenêtre sans enregistrer.
     */
    @FXML
    public void onAnnulerClick() {
        fermer();
    }

    /**
     * Ferme la fenêtre des paramètres.
     */
    private void fermer() {
        Stage fenetre = (Stage) textFieldHote.getScene().getWindow();
        fenetre.close();
    }

    /**
     * Affiche une fenêtre d'information.
     *
     * @param message le texte à afficher
     */
    private void afficherMessage(String message) {
        Alert alerte = new Alert(Alert.AlertType.INFORMATION);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}