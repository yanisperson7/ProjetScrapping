module org.example.projetscrapping {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.htmlunit;

    requires java.desktop;
    requires javafx.swing;
    requires com.twelvemonkeys.imageio.webp;

    requires jakarta.mail;

    requires kernel;
    requires layout;
    requires io;

    requires java.sql;
    requires mysql.connector.j;

    opens fr.cda.voiture to javafx.fxml;
    opens fr.cda.voiture.model to javafx.base;
    exports fr.cda.voiture;
    exports fr.cda.voiture.controller;
    opens fr.cda.voiture.controller to javafx.fxml;

    exports fr.cda.voiture.dao;
    exports fr.cda.voiture.model;
    exports fr.cda.voiture.service;

    requires java.net.http;
    requires com.fasterxml.jackson.databind;
}