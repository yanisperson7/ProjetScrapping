package fr.cda.voiture.scraping;

import fr.cda.voiture.model.AnnonceVoiture;

import java.util.List;

/**
 * Petit programme de test : lance le scraper et affiche les annonces dans la console.
 */
public class TestScraperDistinxion {

    public static void main(String[] args) {
        ScraperDistinxion scraper = new ScraperDistinxion();

        System.out.println("Marques : " + scraper.listerMarques());
        System.out.println("Modèles BMW : " + scraper.listerModeles("BMW"));

        List<AnnonceVoiture> annonces = scraper.rechercher("BMW", "X2");
        System.out.println("Nombre d'annonces : " + annonces.size());
        for (AnnonceVoiture annonce : annonces) {
            System.out.println(annonce);
        }
    }
}
