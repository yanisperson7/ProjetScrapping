package fr.cda.voiture.model;

/**
 * Paramètres de connexion à la base de données MySQL.
 */
public class ParametresBdd {
    private String hote;
    private String port;
    private String base;
    private String utilisateur;
    private String motDePasse;

    /**
     * @param hote        adresse du serveur
     * @param port        port du serveur
     * @param base        nom de la base
     * @param utilisateur utilisateur MySQL
     * @param motDePasse  mot de passe MySQL
     */
    public ParametresBdd(String hote, String port, String base, String utilisateur, String motDePasse) {
        this.hote = hote;
        this.port = port;
        this.base = base;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    public String getUrlJdbc() {
        return "jdbc:mysql://" + hote + ":" + port + "/" + base;
    }

    public String getHote() {
        return hote;
    }

    public String getPort() {
        return port;
    }

    public String getBase() {
        return base;
    }

    public String getUtilisateur() {
        return utilisateur;
    }

    public String getMotDePasse() {
        return motDePasse;
    }
}