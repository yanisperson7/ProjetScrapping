package fr.cda.voiture.model;

/**
 * Site de vente sur lequel une annonce a été trouvée.
 * Chaque valeur correspond à un site que l'application sait scraper.
 */
public enum Site {
    DISTINXION("Distinxion"),
    LEBONCOIN("Leboncoin"),
    GUERCOET("Guer Coët Automobiles");

    private final String libelle;

    /**
     * Construit une valeur de site avec son libellé.
     *
     * @param libelle le texte à afficher
     */
    Site(String libelle) {
        this.libelle = libelle;
    }

    /**
     * @return le libellé affichable du site
     */
    public String getLibelle() {
        return libelle;
    }
}