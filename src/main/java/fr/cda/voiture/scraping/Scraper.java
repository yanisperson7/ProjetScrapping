package fr.cda.voiture.scraping;

import fr.cda.voiture.model.AnnonceVoiture;
import org.htmlunit.BrowserVersion;
import org.htmlunit.WebClient;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class Scraper {

    protected static final int MAX_RESULTATS = 50;
    protected static final String NON_CHIFFRES = "\\D";
    protected static final Logger LOGGER = Logger.getLogger(Scraper.class.getName());

    protected WebClient creerWebClient() {
        WebClient webClient = new WebClient(BrowserVersion.CHROME);
        webClient.getOptions().setTimeout(10000);
        webClient.getOptions().setJavaScriptEnabled(false);
        webClient.getOptions().setCssEnabled(false);
        webClient.getOptions().setThrowExceptionOnScriptError(false);
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        return webClient;
    }

    public abstract List<AnnonceVoiture> rechercher(String marque, String modele);
}