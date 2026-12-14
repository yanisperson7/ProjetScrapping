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
 * Accès aux annonces avec JDBC.
 * <p>
 * La base est normalisée : la marque, le modèle, l'énergie, la transmission et le site
 * sont dans leurs propres tables, et l'annonce ne garde que leurs identifiants.
 */
public class AnnonceDAOImpl implements AnnonceDAO {

    private Connection connection;

    /**
     * @param connection la connexion à la base (MySQL dans l'application, H2 dans les tests)
     */
    public AnnonceDAOImpl(Connection connection) {
        this.connection = connection;
    }

    /**
     * Enregistre une annonce. Si elle existe déjà (même URL), elle est ignorée.
     * <p>
     * Pour chaque table (marque, modèle, énergie, transmission) on fait 2 requêtes :
     * - INSERT IGNORE : ajoute la valeur si elle n'existe pas encore (sinon rien ne se passe)
     * - SELECT id : récupère son numéro, qu'on met ensuite dans l'annonce
     *
     * @param a l'annonce à enregistrer
     * @return true si l'annonce a été ajoutée, false si elle existait déjà
     */
    @Override
    public boolean creer(AnnonceVoiture a) {
        try {

            // ----- 1. La marque -----
            PreparedStatement ps = connection.prepareStatement("INSERT IGNORE INTO marque (nom) VALUES (?)");
            ps.setString(1, a.getMarque());
            ps.executeUpdate();

            ps = connection.prepareStatement("SELECT id FROM marque WHERE nom = ?");
            ps.setString(1, a.getMarque());
            ResultSet rs = ps.executeQuery();
            rs.next();
            int idMarque = rs.getInt("id");

            // ----- 2. Le modèle (il appartient à la marque) -----
            ps = connection.prepareStatement("INSERT IGNORE INTO modele (nom, id_marque) VALUES (?, ?)");
            ps.setString(1, a.getModele());
            ps.setInt(2, idMarque);
            ps.executeUpdate();

            ps = connection.prepareStatement("SELECT id FROM modele WHERE nom = ? AND id_marque = ?");
            ps.setString(1, a.getModele());
            ps.setInt(2, idMarque);
            rs = ps.executeQuery();
            rs.next();
            int idModele = rs.getInt("id");

            // ----- 3. L'énergie -----
            ps = connection.prepareStatement("INSERT IGNORE INTO energie (libelle) VALUES (?)");
            ps.setString(1, a.getEnergie());
            ps.executeUpdate();

            ps = connection.prepareStatement("SELECT id FROM energie WHERE libelle = ?");
            ps.setString(1, a.getEnergie());
            rs = ps.executeQuery();
            rs.next();
            int idEnergie = rs.getInt("id");

            // ----- 4. La transmission -----
            ps = connection.prepareStatement("INSERT IGNORE INTO transmission (libelle) VALUES (?)");
            ps.setString(1, a.getTransmission());
            ps.executeUpdate();

            ps = connection.prepareStatement("SELECT id FROM transmission WHERE libelle = ?");
            ps.setString(1, a.getTransmission());
            rs = ps.executeQuery();
            rs.next();
            int idTransmission = rs.getInt("id");

            // ----- 5. Le site (déjà dans la table grâce au script SQL) -----
            ps = connection.prepareStatement("SELECT id FROM site WHERE nom = ?");
            ps.setString(1, a.getSite().name());   // ex : "DISTINXION"
            rs = ps.executeQuery();
            rs.next();
            int idSite = rs.getInt("id");

            // ----- 6. L'annonce, avec tous les numéros récupérés -----
            ps = connection.prepareStatement("INSERT IGNORE INTO annonce (prix, kms, annee, lieu, url_photo, description, "
                    + "url_annonce, id_modele, id_energie, id_transmission, id_site) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
            ps.setInt(1, a.getPrix());
            ps.setInt(2, a.getKms());
            ps.setInt(3, a.getAnnee());
            ps.setString(4, a.getLieu());
            ps.setString(5, a.getUrlPhoto());
            ps.setString(6, a.getDescription());
            ps.setString(7, a.getUrlAnnonce());
            ps.setInt(8, idModele);
            ps.setInt(9, idEnergie);
            ps.setInt(10, idTransmission);
            ps.setInt(11, idSite);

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
        // Les JOIN relient l'annonce aux autres tables pour retrouver les noms
        String query = """
        SELECT a.id, a.prix, a.kms, a.annee, a.lieu, a.url_photo, a.description, a.url_annonce,
               ma.nom AS marque, mo.nom AS modele,
               e.libelle AS energie, t.libelle AS transmission, s.nom AS site
        FROM annonce a
        INNER JOIN modele mo ON a.id_modele = mo.id
        INNER JOIN marque ma ON mo.id_marque = ma.id
        INNER JOIN site s ON a.id_site = s.id
        INNER JOIN energie e ON a.id_energie = e.id
        INNER JOIN transmission t ON a.id_transmission = t.id
        """;

        List<AnnonceVoiture> listeAnnonces = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AnnonceVoiture a = new AnnonceVoiture();
                a.setIdAnnonce(rs.getInt("id"));
                a.setMarque(rs.getString("marque"));
                a.setModele(rs.getString("modele"));
                a.setEnergie(rs.getString("energie"));
                a.setKms(rs.getInt("kms"));
                a.setPrix(rs.getInt("prix"));
                a.setAnnee(rs.getInt("annee"));
                a.setLieu(rs.getString("lieu"));
                a.setTransmission(rs.getString("transmission"));
                a.setUrlPhoto(rs.getString("url_photo"));
                a.setDescription(rs.getString("description"));
                a.setSite(Site.valueOf(rs.getString("site")));   // "DISTINXION" -> Site.DISTINXION
                a.setUrlAnnonce(rs.getString("url_annonce"));
                listeAnnonces.add(a);
            }
            return listeAnnonces;

        } catch (SQLException e) {
            throw new DAOExceptions("Erreur lors de la lecture des annonces : " + e.getMessage());
        }
    }
}