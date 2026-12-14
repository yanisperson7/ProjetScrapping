import fr.cda.voiture.service.EnvoiMail;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class EnvoiMailTest {

    @Test
    void envoyerMail() throws IOException {
        // Le mail est envoyé à l'expéditeur lui-même
        Properties constantes = new Properties();
        try (FileInputStream flux = new FileInputStream("constantes.properties")) {
            constantes.load(flux);
        }

        String destinataire = constantes.getProperty("mail.expediteur");

        // Un petit fichier à mettre en pièce jointe
        Path fichier = Path.of("test-mail.txt");
        Files.writeString(fichier, "Test de l'envoi de mail");

        assertTrue(EnvoiMail.envoyer(destinataire, fichier.toString()));

        Files.delete(fichier);
    }
}