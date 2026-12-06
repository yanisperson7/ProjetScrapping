package fr.cda.voiture.dao;

/**
 * Erreur survenue lors d'un accès à la base de données (paramètres absents, connexion impossible, requête en échec...).
 */
public class DAOExceptions extends RuntimeException {
    public DAOExceptions(String message) {
        super(message);
    }
}
