package fr.cda.voiture.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class EnvoiMail {

    /**
     * Envoie un mail avec le fichier donné en pièce jointe.
     * L'envoi échoue si constantes.properties est absent,
     *
     * @param destinataire l'adresse email saisie par l'utilisateur
     * @param fichier      le chemin du fichier à joindre
     * @return true si l'envoi a réussi, false sinon
     */
    public static boolean envoyer(String destinataire, String fichier) {
        Properties constantes = new Properties();

        try (InputStreamReader flux = new InputStreamReader(new FileInputStream("constantes.properties"), StandardCharsets.UTF_8)) {
            constantes.load(flux);
        } catch (IOException e) {
            System.out.println("Impossible de lire constantes.properties : " + e.getMessage());
            return false;
        }

        String expediteur = constantes.getProperty("mail.expediteur");
        String sujet = constantes.getProperty("mail.sujet");
        String corps = constantes.getProperty("mail.corps");
        String motDePasse = constantes.getProperty("mail.motdepasse");

        // Clé Valeur de type String
        Properties prop = new Properties();
        // Se connecter au serveur d'envoi
        prop.put("mail.smtp.host", "smtp.gmail.com"); // Adresse du serveur qui va envoyer le mail
        prop.put("mail.smtp.port", "465"); // Port de connexion SMTP du serveur
        prop.put("mail.smtp.auth", "true"); // Exige une authentification
        prop.put("mail.smtp.ssl.enable", "true"); // Active le chiffrement SSL de la connexion

        // Session de messagerie
        Session session = Session.getInstance(prop, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(expediteur, motDePasse);
            }
        });

        try {
            // le texte
            MimeBodyPart texte = new MimeBodyPart();
            texte.setText(corps, "UTF-8");

            // le fichier joint
            MimeBodyPart piece = new MimeBodyPart();
            piece.attachFile(fichier);

            // Conteneur de parties (morceaux dans le mail)
            Multipart contenu = new MimeMultipart();
            contenu.addBodyPart(texte);
            contenu.addBodyPart(piece);

            // Crée le message
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(expediteur)); // Format valide
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinataire)); // Destinataire
            message.setSubject(sujet, "UTF-8"); // Objet
            message.setContent(contenu); // Pose le contenu

            // Ouverture de connexion, authentification et transmission du message
            Transport.send(message);
            return true;

        } catch (Exception e) {
            System.out.println("Erreur d'envoi : " + e.getMessage());
            return false;
        }
    }
}
