package fr.cda.voiture.service;

import fr.cda.voiture.dao.AnnonceDAO;
import fr.cda.voiture.dao.DAOFactory;
import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;
import fr.cda.voiture.scraping.ScraperDistinxion;
import fr.cda.voiture.scraping.ScraperGuerCoet;

import java.util.ArrayList;
import java.util.List;

/**
 * Service de recherche d'annonces.
 * Fait le lien entre le controller, les scrapers et la base de données.
 */
public class AnnonceService {

    private final ScraperDistinxion scraperDistinxion = new ScraperDistinxion();
    private final ScraperGuerCoet scraperGuerCoet = new ScraperGuerCoet();
    private AnnonceDAO annonceDAO;

    /**
     * Constructeur utilisé par l'application.
     * Le DAO sera créé au moment d'enregistrer en base.
     */
    public AnnonceService() {
    }

    /**
     * Constructeur utilisé par les tests : on lui donne le DAO à utiliser.
     *
     * @param annonceDAO le DAO des annonces
     */
    public AnnonceService(AnnonceDAO annonceDAO) {
        this.annonceDAO = annonceDAO;
    }

    /**
     * @return la liste des marques disponibles
     */
    public List<String> getMarques() {
        return scraperDistinxion.listerMarques();
    }

    /**
     * @param marque la marque choisie
     * @return la liste des modèles de cette marque
     */
    public List<String> getModeles(String marque) {
        return scraperDistinxion.listerModeles(marque);
    }

    /**
     * Lance la recherche sur les sites cochés par l'utilisateur.
     *
     * @param marque la marque choisie
     * @param modele le modèle choisi
     * @param sites  les sites cochés
     * @return les annonces trouvées
     */
    public List<AnnonceVoiture> rechercher(String marque, String modele, List<Site> sites) {
        List<AnnonceVoiture> resultats = new ArrayList<>();

        if (sites.contains(Site.DISTINXION)) {
            resultats.addAll(scraperDistinxion.rechercher(marque, modele));
        }

        if (sites.contains(Site.GUERCOET)) {
            resultats.addAll(scraperGuerCoet.rechercher(marque, modele));
        }
        // Les autres sites seront ajoutés ici, sur le même modèle

        return resultats;
    }

    /**
     * Enregistre les annonces en base de données (les doublons sont ignorés).
     *
     * @param annonces les annonces à enregistrer
     * @return le nombre d'annonces ajoutées
     */
    public int enregistrerEnBase(List<AnnonceVoiture> annonces) {
        // Dans l'application, le DAO est créé ici
        if (annonceDAO == null) {
            annonceDAO = DAOFactory.getInstance().getAnnonceDAO();
        }

        int nombreAjoutees = 0;
        for (AnnonceVoiture annonce : annonces) {
            if (annonceDAO.creer(annonce)) {
                nombreAjoutees++;
            }
        }
        return nombreAjoutees;
    }
}