package fr.cda.voiture.common;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Chiffrement et déchiffrement AES de fichiers texte.
 */
public class ChiffrementAES {
    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int TAILLE_IV = 12;    // en octets
    private static final int TAILLE_TAG = 128;   // contrôle d'intégrité, en bits

    private ChiffrementAES() { }

    /**
     * Génère une nouvelle clé AES de 256 bits.
     *
     * @return la clé générée
     * @throws GeneralSecurityException si l'algorithme AES n'est pas disponible
     */
    public static SecretKey genererCle() throws GeneralSecurityException {
        KeyGenerator generateur = KeyGenerator.getInstance("AES");
        generateur.init(256);
        return generateur.generateKey();
    }

    /**
     * Écrit la clé dans un fichier, en Base64.
     *
     * @param cle     la clé à sauvegarder
     * @param fichier le fichier de destination
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public static void sauvegarderCle(SecretKey cle, Path fichier) throws IOException {
        Files.writeString(fichier, Base64.getEncoder().encodeToString(cle.getEncoded()));
    }

    /**
     * Relit une clé sauvegardée avec sauvegarderCle.
     *
     * @param fichier le fichier contenant la clé
     * @return la clé AES
     * @throws IOException si le fichier ne peut pas être lu
     */
    public static SecretKey chargerCle(Path fichier) throws IOException {
        byte[] octets = Base64.getDecoder().decode(Files.readString(fichier).trim());
        return new SecretKeySpec(octets, "AES");
    }

    /**
     * Chiffre un texte et l'écrit dans un fichier texte.
     *
     * @param texte le texte en clair
     * @param cle la clé AES
     * @param fichier le fichier chiffré à créer
     * @throws GeneralSecurityException si le chiffrement échoue
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public static void chiffrer(String texte, SecretKey cle, Path fichier)
            throws GeneralSecurityException, IOException {
        byte[] iv = new byte[TAILLE_IV];
        new SecureRandom().nextBytes(iv);                       // IV aléatoire

        Cipher cipher = Cipher.getInstance(ALGO);
        cipher.init(Cipher.ENCRYPT_MODE, cle, new GCMParameterSpec(TAILLE_TAG, iv));
        byte[] chiffre = cipher.doFinal(texte.getBytes(StandardCharsets.UTF_8));

        ByteBuffer tampon = ByteBuffer.allocate(iv.length + chiffre.length);
        tampon.put(iv).put(chiffre);                            // IV d'abord, puis les données
        Files.writeString(fichier, Base64.getEncoder().encodeToString(tampon.array()));
    }

    /**
     * Relit un fichier chiffré et renvoie le texte en clair.
     *
     * @param cle     la clé AES
     * @param fichier le fichier chiffré
     * @return le texte déchiffré
     * @throws GeneralSecurityException si le déchiffrement échoue (mauvaise clé, fichier modifié)
     * @throws IOException si le fichier ne peut pas être lu
     */
    public static String dechiffrer(SecretKey cle, Path fichier)
            throws GeneralSecurityException, IOException {
        byte[] contenu = Base64.getDecoder().decode(Files.readString(fichier).trim());

        Cipher cipher = Cipher.getInstance(ALGO);
        cipher.init(Cipher.DECRYPT_MODE, cle,
                new GCMParameterSpec(TAILLE_TAG, contenu, 0, TAILLE_IV)); // les 12 premiers octets = IV
        byte[] clair = cipher.doFinal(contenu, TAILLE_IV, contenu.length - TAILLE_IV);
        return new String(clair, StandardCharsets.UTF_8);
    }
}