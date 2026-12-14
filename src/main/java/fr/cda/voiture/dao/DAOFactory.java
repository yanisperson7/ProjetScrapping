package fr.cda.voiture.dao;

import fr.cda.voiture.model.ParametresBdd;
import fr.cda.voiture.service.ParametresService;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Accès à la base de données.
 * Les paramètres de connexion sont ceux saisis dans la fenêtre
 */
public class DAOFactory {
    private static DAOFactory instance;

    private DAOFactory() {
        try {
            // Chargement du pilote JDBC de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DAOExceptions("Erreur de configuration");
        }
    }

    /**
     * @return l'unique instance de DAOFactory
     */
    public static DAOFactory getInstance() {
        if (instance == null) {
            instance = new DAOFactory();
        }
        return instance;
    }

    /**
     * Ouvre une connexion à la base.
     *
     */
    public Connection getConnection() {
        ParametresBdd parametres;
        try {
            parametres = new ParametresService().charger();
        } catch (Exception e) {
            throw new DAOExceptions("Impossible de lire les paramètres de la base : " + e.getMessage());
        }

        if (parametres == null) {
            throw new DAOExceptions("Paramètres de la base non définis : menu Paramètres > Base de données.");
        }

        try {
            return DriverManager.getConnection(parametres.getUrlJdbc(),
                    parametres.getUtilisateur(), parametres.getMotDePasse());
        } catch (SQLException e) {
            throw new DAOExceptions("Connexion impossible : " + e.getMessage());
        }
    }

    /**
     * @return le DAO des annonces
     */
    public AnnonceDAO getAnnonceDAO() {
        return new AnnonceDAOImpl(getConnection());
    }
}