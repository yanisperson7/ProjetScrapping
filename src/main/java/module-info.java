module org.example.projetscrapping {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.htmlunit;

    opens fr.cda.voiture to javafx.fxml;
    exports fr.cda.voiture;
    exports fr.cda.voiture.controller;
    opens fr.cda.voiture.controller to javafx.fxml;
}