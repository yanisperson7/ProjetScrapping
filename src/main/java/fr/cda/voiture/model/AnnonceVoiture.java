package fr.cda.voiture.model;

/**
 * Annonce de voiture d'occasion récupérée sur un site de vente.
 * <p>
 * L'énergie et la transmission sont stockées telles qu'affichées sur le site
 * (ex : "Hybride rechargeable", "Boîte auto"), car chaque site les nomme différemment.
 * Une annonce issue du scraping a un id à 0 : la base de données lui en attribue un
 * lors de l'enregistrement.
 */
public class AnnonceVoiture {
    private int idAnnonce;
    private String marque;
    private String modele;
    private String energie;
    private int kms;
    private int prix;
    private int annee;
    private String lieu;
    private String transmission;
    private String urlPhoto;
    private String description;
    private Site site;
    private String urlAnnonce;

    /**
     * Construit une annonce relue depuis la base de données (avec son identifiant).
     *
     * @param idAnnonce    identifiant en base
     * @param marque       marque du véhicule
     * @param modele       modèle du véhicule
     * @param energie      énergie telle qu'affichée sur le site
     * @param kms          kilométrage
     * @param prix         prix en euros
     * @param annee        année de mise en circulation
     * @param lieu         ville ou code postal
     * @param transmission transmission telle qu'affichée sur le site
     * @param urlPhoto     URL de la photo
     * @param description  texte de l'annonce
     * @param site         site d'origine
     * @param urlAnnonce   URL de l'annonce sur le site
     */
    public AnnonceVoiture(int idAnnonce, String marque, String modele, String energie, int kms, int prix, int annee, String lieu, String transmission, String urlPhoto, String description, Site site, String urlAnnonce) {
        this.idAnnonce = idAnnonce;
        this.marque = marque;
        this.modele = modele;
        this.energie = energie;
        this.kms = kms;
        this.prix = prix;
        this.annee = annee;
        this.lieu = lieu;
        this.transmission = transmission;
        this.urlPhoto = urlPhoto;
        this.description = description;
        this.site = site;
        this.urlAnnonce = urlAnnonce;
    }

    /**
     * Construit une annonce issue du scraping (sans identifiant, pas encore en base).
     *
     * @param marque       marque du véhicule
     * @param modele       modèle du véhicule
     * @param energie      énergie telle qu'affichée sur le site
     * @param kms          kilométrage
     * @param prix         prix en euros
     * @param annee        année de mise en circulation
     * @param lieu         ville ou code postal
     * @param transmission transmission telle qu'affichée sur le site
     * @param urlPhoto     URL de la photo
     * @param description  texte de l'annonce
     * @param site         site d'origine
     * @param urlAnnonce   URL de l'annonce sur le site
     */
    public AnnonceVoiture(String marque, String modele, String energie, int kms, int prix, int annee, String lieu, String transmission, String urlPhoto, String description, Site site, String urlAnnonce) {
        this.marque = marque;
        this.modele = modele;
        this.energie = energie;
        this.kms = kms;
        this.prix = prix;
        this.annee = annee;
        this.lieu = lieu;
        this.transmission = transmission;
        this.urlPhoto = urlPhoto;
        this.description = description;
        this.site = site;
        this.urlAnnonce = urlAnnonce;
    }

    public AnnonceVoiture() {
    }

    public int getIdAnnonce() {
        return idAnnonce;
    }

    public void setIdAnnonce(int idAnnonce) {
        this.idAnnonce = idAnnonce;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public String getEnergie() {
        return energie;
    }

    public void setEnergie(String energie) {
        this.energie = energie;
    }

    public int getKms() {
        return kms;
    }

    public void setKms(int kms) {
        this.kms = kms;
    }

    public int getPrix() {
        return prix;
    }

    public void setPrix(int prix) {
        this.prix = prix;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getTransmission() {
        return transmission;
    }

    public void setTransmission(String transmission) {
        this.transmission = transmission;
    }

    public String getUrlPhoto() {
        return urlPhoto;
    }

    public void setUrlPhoto(String urlPhoto) {
        this.urlPhoto = urlPhoto;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }

    public String getUrlAnnonce() {
        return urlAnnonce;
    }

    public void setUrlAnnonce(String urlAnnonce) {
        this.urlAnnonce = urlAnnonce;
    }

    @Override
    public String toString() {
        return "AnnonceVoiture{" +
                "idAnnonce=" + idAnnonce +
                ", marque='" + marque + '\'' +
                ", modele='" + modele + '\'' +
                ", energie='" + energie + '\'' +
                ", kms=" + kms +
                ", prix=" + prix +
                ", annee=" + annee +
                ", lieu='" + lieu + '\'' +
                ", transmission='" + transmission + '\'' +
                ", urlPhoto='" + urlPhoto + '\'' +
                ", description='" + description + '\'' +
                ", site=" + site +
                ", urlAnnonce='" + urlAnnonce + '\'' +
                '}';
    }
}