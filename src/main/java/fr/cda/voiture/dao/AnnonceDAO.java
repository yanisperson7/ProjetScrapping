package fr.cda.voiture.dao;

import fr.cda.voiture.model.AnnonceVoiture;

import java.util.List;

/**
 * Accès aux annonces enregistrées dans la base de données.
 */
public interface AnnonceDAO {
    boolean creer(AnnonceVoiture a);
    List<AnnonceVoiture> lister();
}
