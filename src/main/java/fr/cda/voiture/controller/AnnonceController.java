package fr.cda.voiture.projetscrapping.controller;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AnnonceController {
    @FXML
    private ComboBox comboMarque;
    @FXML
    private ComboBox comboModele;
    @FXML
    private TextField textFieldVilleCP;
    @FXML
    private CheckBox checkLeBonCoin;
    @FXML
    private CheckBox checkLaCentrale;
    @FXML
    private CheckBox checkAutoScout24;

    public void effacer() {
        // Listes déroulantes
        comboMarque.getSelectionModel().clearSelection();
        comboModele.getSelectionModel().clearSelection();

        // Champ texte
        textFieldVilleCP.clear();

        // Cases à cocher
        checkLeBonCoin.setSelected(false);
        checkLaCentrale.setSelected(false);
        checkAutoScout24.setSelected(false);
    }

}
