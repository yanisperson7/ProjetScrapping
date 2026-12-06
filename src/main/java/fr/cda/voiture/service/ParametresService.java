package fr.cda.voiture.service;

import fr.cda.voiture.common.ChiffrementAES;
import fr.cda.voiture.model.ParametresBdd;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Properties;

/**
 * Enregistrement et lecture des paramètres de la base de données dans un fichier chiffré en AES (parametres.enc).
 * La clé AES est générée au premier lancement et sauvegardée dans aes.key.
 * Les deux fichiers sont ignorés par Git.
 */
public class ParametresService {

    private static final Path FICHIER_CLE = Path.of("aes.key");
    private static final Path FICHIER_PARAMETRES = Path.of("parametres.enc");

    private SecretKey cle;

    /**
     * Charge la clé AES, ou la génère si c'est le premier lancement.
     */
    public ParametresService() {
        try {
            if (Files.exists(FICHIER_CLE)) {
                cle = ChiffrementAES.chargerCle(FICHIER_CLE);
            } else {
                cle = ChiffrementAES.genererCle();
                ChiffrementAES.sauvegarderCle(cle, FICHIER_CLE);
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible de charger la clé AES", e);
        }
    }

    /**
     * Chiffre et enregistre les paramètres dans parametres.enc.
     *
     * @param parametres les paramètres saisis par l'utilisateur
     * @throws GeneralSecurityException si le chiffrement échoue
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public void enregistrer(ParametresBdd parametres) throws GeneralSecurityException, IOException {
        // Le texte à chiffrer, une ligne par paramètre
        String texte = "hote=" + parametres.getHote() + "\n"
                + "port=" + parametres.getPort() + "\n"
                + "base=" + parametres.getBase() + "\n"
                + "utilisateur=" + parametres.getUtilisateur() + "\n"
                + "motdepasse=" + parametres.getMotDePasse() + "\n";

        ChiffrementAES.chiffrer(texte, cle, FICHIER_PARAMETRES);
    }

    /**
     * Déchiffre parametres.enc et renvoie les paramètres.
     *
     * @return les paramètres, ou null si aucun paramètre n'a encore été enregistré
     * @throws GeneralSecurityException si le déchiffrement échoue
     * @throws IOException si le fichier ne peut pas être lu
     */
    public ParametresBdd charger() throws GeneralSecurityException, IOException {
        if (!Files.exists(FICHIER_PARAMETRES)) {
            return null;
        }

        String texte = ChiffrementAES.dechiffrer(cle, FICHIER_PARAMETRES);

        Properties valeurs = new Properties();
        valeurs.load(new StringReader(texte));

        return new ParametresBdd(
                valeurs.getProperty("hote"),
                valeurs.getProperty("port"),
                valeurs.getProperty("base"),
                valeurs.getProperty("utilisateur"),
                valeurs.getProperty("motdepasse"));
    }
}