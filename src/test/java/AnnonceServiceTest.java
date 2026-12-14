import fr.cda.voiture.dao.AnnonceDAO;
import fr.cda.voiture.dao.AnnonceDAOImpl;
import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;
import fr.cda.voiture.service.AnnonceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnnonceServiceTest {
    private Connection connection;
    private AnnonceDAO dao;
    private AnnonceService annonceService;
    private AnnonceVoiture annonce;

    @BeforeEach
    void setUp() throws SQLException {
        // Base H2 en mémoire, qui comprend le SQL de MySQL (INSERT IGNORE)
        connection = DriverManager.getConnection("jdbc:h2:mem:findcar;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        try (Statement st = connection.createStatement()) {
            st.execute("create table marque (id int auto_increment primary key, nom varchar(50) unique)");
            st.execute("create table modele (id int auto_increment primary key, nom varchar(50), id_marque int, unique (nom, id_marque))");
            st.execute("create table energie (id int auto_increment primary key, libelle varchar(50) unique)");
            st.execute("create table transmission (id int auto_increment primary key, libelle varchar(50) unique)");
            st.execute("create table site (id int auto_increment primary key, nom varchar(50) unique)");
            st.execute("insert into site (nom) values ('DISTINXION')");
            st.execute("create table annonce (id int auto_increment primary key, prix int, kms int, annee int, "
                    + "lieu varchar(100), url_photo varchar(500), description varchar(1000), url_annonce varchar(500) unique, "
                    + "id_modele int, id_energie int, id_transmission int, id_site int)");
        }
        dao = new AnnonceDAOImpl(connection);
        annonceService = new AnnonceService(dao);

        // Une annonce de test
        annonce = new AnnonceVoiture();
        annonce.setMarque("Renault");
        annonce.setModele("Clio");
        annonce.setEnergie("Essence");
        annonce.setTransmission("Manuelle");
        annonce.setPrix(15000);
        annonce.setKms(40000);
        annonce.setAnnee(2020);
        annonce.setLieu("Lorient");
        annonce.setUrlPhoto("https://exemple.fr/photo.jpg");
        annonce.setDescription("Renault Clio blanche");
        annonce.setUrlAnnonce("https://exemple.fr/annonce/1");
        annonce.setSite(Site.DISTINXION);
    }

    @AfterEach
    void purgeBDD() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("drop all objects");
        }
        connection.close();
    }

    @Test
    void enregistrerEnBase() {
        int nombreAjoutees = annonceService.enregistrerEnBase(List.of(annonce));
        assertEquals(1, nombreAjoutees);
        assertEquals(1, dao.lister().size());
    }
}