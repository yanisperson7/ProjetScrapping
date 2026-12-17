package fr.cda.voiture.model;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;

/**
 * Annonce de voiture d'occasion récupérée sur un site de vente.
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

    /** Photo téléchargée (gardée en mémoire pour ne pas la retélécharger à chaque affichage). */
    private Image imagePhoto;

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

    public ImageView getPhoto() {
        if (urlPhoto == null) {
            return null;
        }

        // Première fois : on télécharge la photo
        if (imagePhoto == null) {
            try {
                URLConnection connexion = new URI(urlPhoto).toURL().openConnection();
                connexion.setRequestProperty("User-Agent", "Mozilla/5.0");         // on se présente comme un navigateur

                try (InputStream flux = connexion.getInputStream()) {              // on récupère les octets de l'image
                    BufferedImage imageWebp = ImageIO.read(flux);                  // lits les octots pour en faire une image java, la dépendance TwelveMonkeys permet à ImageIO de lire ce format
                    imagePhoto = SwingFXUtils.toFXImage(imageWebp, null);    // Convertit la BufferedImage en Image JavaFX, puis la range dans l'attribut imagePhoto
                }
            } catch (Exception e) {
                System.out.println("Photo impossible à charger : " + urlPhoto);
                return null;
            }
        }

        ImageView photo = new ImageView(imagePhoto);
        photo.setFitWidth(150);          // largeur dans le tableau
        photo.setPreserveRatio(true);    // on garde les proportions
        return photo;
    }
}