package fr.cda.voiture.scraping;

import fr.cda.voiture.model.AnnonceVoiture;
import fr.cda.voiture.model.Site;
import org.htmlunit.BrowserVersion;
import org.htmlunit.HttpMethod;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlPage;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

/**
 * Scraper du site Guer Coët Automobiles (https://www.guercoetauto.com).
 * On lit la page de la marque, et on garde les voitures du modèle choisi.
 */
public class ScraperGuerCoet {

    /**
     * Nombre maximum d'annonces renvoyées.
     */
    private static final int MAX_RESULTATS = 50;

    /**
     * Crée et configure le "navigateur" de HtmlUnit.
     *
     * @return le WebClient prêt à l'emploi
     */
    private WebClient creerWebClient() {
        WebClient webClient = new WebClient(BrowserVersion.CHROME);
        webClient.getOptions().setTimeout(10000);
        webClient.getOptions().setJavaScriptEnabled(false);
        webClient.getOptions().setCssEnabled(false);
        webClient.getOptions().setThrowExceptionOnScriptError(false);
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        return webClient;
    }

    /**
     * Recherche les annonces d'une marque et d'un modèle sur Guer Coët.
     *
     * @param marque la marque choisie
     * @param modele le modèle choisi
     * @return la liste des annonces trouvées (vide si erreur)
     */
    public List<AnnonceVoiture> rechercher(String marque, String modele) {
        List<AnnonceVoiture> annonces = new ArrayList<>();
        WebClient webClient = creerWebClient();

        try {
            // "PEUGEOT" -> "https://www.guercoetauto.com/marque/peugeot/"
            String url = "https://www.guercoetauto.com/marque/" + marque.toLowerCase().replace(" ", "-") + "/";
            URI uri = new URI(url);
            WebRequest wr = new WebRequest(uri.toURL(), HttpMethod.GET);
            wr.setAdditionalHeader("Referer", "https://www.guercoetauto.com/");

            HtmlPage page = webClient.getPage(wr);

            // Chaque voiture est dans un bloc <div role="article">
            List<HtmlElement> cartes = page.getByXPath("//div[@role='article']");

            for (HtmlElement carte : cartes) {

                // On s'arrête à 50 annonces
                if (annonces.size() >= MAX_RESULTATS) {
                    break;
                }

                // Titre
                HtmlElement titre = carte.getFirstByXPath(".//div[contains(@class,'infomarque')]");

                // On garde seulement les voitures du modèle choisi
                if (titre != null && titre.asNormalizedText().toUpperCase().contains(modele.toUpperCase())) {

                    AnnonceVoiture annonce = new AnnonceVoiture();
                    annonce.setSite(Site.GUERCOET);
                    annonce.setMarque(marque);
                    annonce.setModele(modele);
                    annonce.setLieu("Guer (56)"); // toutes les voitures sont dans le garage de Guer
                    // Lien de l'annonce
                    HtmlElement lien = carte.getFirstByXPath(".//a");
                    annonce.setUrlAnnonce(lien.getAttribute("href"));

                    // L'énergie et la boîte de vitesses ne sont que sur la page de la voiture
                    HtmlPage pageVoiture = webClient.getPage(lien.getAttribute("href"));
                    HtmlElement energie = pageVoiture.getFirstByXPath("//span[@itemprop='fuelType']");
                    HtmlElement boite = pageVoiture.getFirstByXPath("//span[@itemprop='vehicleTransmission']");
                    annonce.setEnergie(energie.asNormalizedText());        // ex : "Essence"
                    annonce.setTransmission(boite.asNormalizedText());     // ex : "Manuelle"

                    // "1.2 PURETECH ACTIVE 5P" -> "PEUGEOT 108 1.2 PURETECH ACTIVE 5P"
                    HtmlElement version = carte.getFirstByXPath(".//div[contains(@class,'infomodele')]");
                    annonce.setDescription(titre.asNormalizedText() + " " + version.asNormalizedText());

                    // Année et kilomètres
                    HtmlElement infos = carte.getFirstByXPath(".//div[contains(@class,'infokil')]");
                    String texte = infos.asNormalizedText().replace("\u00A0", " ");
                    String[] morceaux = texte.split(" - ");
                    if (morceaux.length == 2) {
                        annonce.setAnnee(Integer.parseInt(morceaux[0].replaceAll("[^0-9]", "")));
                        annonce.setKms(Integer.parseInt(morceaux[1].replaceAll("[^0-9]", "")));
                    }

                    // "5 990 €" -> 5990
                    HtmlElement prix = carte.getFirstByXPath(".//div[contains(@class,'infoprice')]");
                    annonce.setPrix(Integer.parseInt(prix.asNormalizedText().replaceAll("[^0-9]", "")));

                    // Photo
                    HtmlElement image = carte.getFirstByXPath(".//img");
                    // Le site charge les photos plus tard (chargement différé) :
                    // "src" contient une image vide, la vraie adresse est dans "data-lazy-src"
                    String photo = image.getAttribute("src");
                    if (photo.startsWith("data:")) {
                        photo = image.getAttribute("data-lazy-src");
                    }
                    annonce.setUrlPhoto(photo);

                    annonces.add(annonce);
                }
            }
        } catch (URISyntaxException | IOException | NumberFormatException e) {
            System.err.println("Erreur lors du scraping de Guer Coët : " + e.getMessage());
        } finally {
            webClient.close();
        }

        return annonces;
    }
}