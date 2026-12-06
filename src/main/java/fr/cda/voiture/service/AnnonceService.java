package fr.cda.voiture.service;

import fr.cda.voiture.dao.AnnonceDAO;
import fr.cda.voiture.dao.AnnonceDAOImpl;
import fr.cda.voiture.dao.DAOFactory;
import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;
import fr.cda.voiture.scraping.ScraperDistinxion;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de recherche d'annonces.
 * Fait le lien entre le controller (la fenêtre) et les scrapers :
 */
public class AnnonceService {

    /** Nombre maximum d'annonces affichées. */
    private static final int MAX_RESULTATS = 50;

    private final ScraperDistinxion scraperDistinxion = new ScraperDistinxion();
    private AnnonceDAO annonceDAO = DAOFactory.getInstance().getAnnonceDAO();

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
     * @return les annonces trouvées (50 maximum)
     */
    public List<AnnonceVoiture> rechercher(String marque, String modele, List<Site> sites) {
        List<AnnonceVoiture> resultats = new ArrayList<>();

        if (sites.contains(Site.DISTINXION)) {
            resultats.addAll(scraperDistinxion.rechercher(marque, modele));
        }
        // Les autres sites seront ajoutés ici, sur le même modèle

        return resultats;
    }
    /**
     * Enregistre les annonces en base de données (les doublons sont ignorés).
     *
     * @param annonces les annonces à enregistrer
     * @return le nombre d'annonces ajoutées
     * @throws SQLException en cas d'erreur avec la base
     */
    public int enregistrerEnBase(List<AnnonceVoiture> annonces) {
        int nombreAjoutees = 0;
        for (AnnonceVoiture annonce : annonces) {
            if (annonceDAO.creer(annonce)) {
                nombreAjoutees++;
            }
        }
        return nombreAjoutees;
    }
}