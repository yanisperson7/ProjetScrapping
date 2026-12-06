package fr.cda.voiture.dao;

import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès à la table "annonce".
 */
public class AnnonceDAOImpl implements AnnonceDAO {
    private final String tableAnnonce = "annonce";
    private final String idCOL = "id";
    private final String marqueCOL = "marque";
    private final String modeleCOL = "modele";
    private final String energieCOL = "energie";
    private final String kmsCOL = "kms";
    private final String prixCOL = "prix";
    private final String anneeCOL = "annee";
    private final String lieuCOL = "lieu";
    private final String transmissionCOL = "transmission";
    private final String urlPhotoCOL = "url_photo";
    private final String descriptionCOL = "description";
    private final String siteCOL = "site";
    private final String urlAnnonceCOL = "url_annonce";

    /**
     * Enregistre une annonce. INSERT IGNORE : si l'URL de l'annonce existe déjà (colonne UNIQUE), MySQL ignore la ligne au lieu de créer un doublon.
     *
     * @param a l'annonce à enregistrer
     * @return true si l'annonce a été ajoutée, false si elle existait déjà
     */
    @Override
    public boolean creer(AnnonceVoiture a) {
        String query = "INSERT IGNORE INTO " + tableAnnonce + " (" + marqueCOL + ", " + modeleCOL + ", "
                + energieCOL + ", " + kmsCOL + ", " + prixCOL + ", " + anneeCOL + ", " + lieuCOL + ", "
                + transmissionCOL + ", " + urlPhotoCOL + ", " + descriptionCOL + ", " + siteCOL + ", "
                + urlAnnonceCOL + ") values(?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection c = DAOFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {
            ps.setString(1, a.getMarque());
            ps.setString(2, a.getModele());
            ps.setString(3, a.getEnergie());
            ps.setInt(4, a.getKms());
            ps.setInt(5, a.getPrix());
            ps.setInt(6, a.getAnnee());
            ps.setString(7, a.getLieu());
            ps.setString(8, a.getTransmission());
            ps.setString(9, a.getUrlPhoto());
            ps.setString(10, a.getDescription());
            ps.setString(11, a.getSite().name());
            ps.setString(12, a.getUrlAnnonce());

            int lignesAjoutees = ps.executeUpdate();
            if (lignesAjoutees == 1) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            throw new DAOExceptions("Erreur lors de l'enregistrement de l'annonce : " + e.getMessage());
        }
    }

    /**
     * @return toutes les annonces enregistrées en base
     */
    @Override
    public List<AnnonceVoiture> lister() {
        String query = "SELECT * FROM " + tableAnnonce;
        List<AnnonceVoiture> listeAnnonces = new ArrayList<>();

        try (Connection c = DAOFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AnnonceVoiture a = new AnnonceVoiture();
                a.setIdAnnonce(rs.getInt(idCOL));
                a.setMarque(rs.getString(marqueCOL));
                a.setModele(rs.getString(modeleCOL));
                a.setEnergie(rs.getString(energieCOL));
                a.setKms(rs.getInt(kmsCOL));
                a.setPrix(rs.getInt(prixCOL));
                a.setAnnee(rs.getInt(anneeCOL));
                a.setLieu(rs.getString(lieuCOL));
                a.setTransmission(rs.getString(transmissionCOL));
                a.setUrlPhoto(rs.getString(urlPhotoCOL));
                a.setDescription(rs.getString(descriptionCOL));
                a.setSite(Site.valueOf(rs.getString(siteCOL)));
                a.setUrlAnnonce(rs.getString(urlAnnonceCOL));
                listeAnnonces.add(a);
            }
            return listeAnnonces;

        } catch (SQLException e) {
            throw new DAOExceptions("Erreur lors de la lecture des annonces : " + e.getMessage());
        }
    }
}