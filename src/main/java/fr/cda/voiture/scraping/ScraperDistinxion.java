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
import java.util.Collections;
import java.util.List;

/**
 * Scraper du site Distinxion (https://www.distinxion.fr).
 */
public class ScraperDistinxion {

    /** Nombre maximum d'annonces renvoyées */
    private static final int MAX_RESULTATS = 50;

    /**
     * Crée le navigateur sans fenêtre de HTMLUnit, avec les mêmes réglages
     * pour les 3 méthodes du scraper.
     *
     * @return un WebClient configuré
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
     * Recherche les annonces d'une marque et d'un modèle sur Distinxion.
     *
     * @param marque la marque choisie (ex : "BMW")
     * @param modele le modèle choisi (ex : "Serie 1")
     * @return la liste des annonces trouvées (vide si erreur)
     */
    public List<AnnonceVoiture> rechercher(String marque, String modele) {
        List<AnnonceVoiture> annonces = new ArrayList<>();

        WebClient webClient = creerWebClient();

        try {
            // "BMW" + "Serie 1"  ->  https://www.distinxion.fr/voitures/bmw/serie-1
            String url = "https://www.distinxion.fr/voitures/" + marque.toLowerCase().replace(" ", "-") + "/" + modele.toLowerCase().replace(" ", "-");
            URI uri = new URI(url);

            WebRequest wr = new WebRequest(uri.toURL(), HttpMethod.GET);
            wr.setAdditionalHeader("Referer", "https://www.distinxion.fr/");

            HtmlPage page = webClient.getPage(wr);
            System.out.println(page.getPage().getTitleText());

            List<HtmlElement> carBlocks = page.getByXPath("//*[contains(@class,'card-body')]");

            for (HtmlElement car : carBlocks) {
                if (annonces.size() >= MAX_RESULTATS) {
                    break;
                }

                // Ligne d'infos
                HtmlElement infos = car.getFirstByXPath(".//p[contains(@class,'card-text')]");

                // Pas de ligne d'infos = pas une annonce (article de blog, encadré...) : suivant
                if (infos == null) {
                    continue;
                }

                // Le site utilise des espaces (&nbsp;), on les remplace par des espaces normaux
                String texte = infos.asNormalizedText().replace("\u00A0", " ");
                String[] morceaux = texte.split(" - ");

                // Une annonce a toujours 4 morceaux : km, année, énergie, boîte
                if (morceaux.length != 4) {
                    continue;
                }

                // "car" est le bloc card-body. La photo, le prix et le lien sont autour, dans son parent il y a la carte complète.
                HtmlElement carte = (HtmlElement) car.getParentNode();

                AnnonceVoiture annonce = new AnnonceVoiture();
                annonce.setSite(Site.DISTINXION);
                annonce.setMarque(marque);
                annonce.setModele(modele);
                annonce.setLieu("Non précisé");   // le lieu n'est pas affiché dans la liste

                // replaceAll("[^0-9]", "") garde uniquement les chiffres : "19564 km" -> "19564"
                annonce.setKms(Integer.parseInt(morceaux[0].replaceAll("[^0-9]", "")));
                annonce.setAnnee(Integer.parseInt(morceaux[1].replaceAll("[^0-9]", "")));
                annonce.setEnergie(morceaux[2].trim());
                annonce.setTransmission(morceaux[3].trim());

                // Lien de l'annonce : le site donne "/voitures/bmw/serie-1/835762", on ajoute le début
                annonce.setUrlAnnonce("https://www.distinxion.fr" + carte.getAttribute("href"));

                // Prix, ex : "31 480€" -> 31480
                HtmlElement prix = carte.getFirstByXPath(".//span[contains(@class,'fw-semibold')]");
                if (prix != null) {
                    annonce.setPrix(Integer.parseInt(prix.asNormalizedText().replaceAll("[^0-9]", "")));
                }

                // Photo : l'URL est dans "src", et "alt" décrit la voiture
                HtmlElement image = carte.getFirstByXPath(".//img");
                if (image != null) {
                    annonce.setUrlPhoto(image.getAttribute("src"));
                    annonce.setDescription(image.getAttribute("alt"));
                }
                annonces.add(annonce);
            }
        } catch (URISyntaxException | IOException | NumberFormatException e) {
            System.err.println("Erreur lors du scraping de Distinxion : " + e.getMessage());
        } finally {
            webClient.close();
        }
        return annonces;
    }

    /**
     * Récupère la liste des marques sur la page d'accueil de Distinxion colonne "Par marque" du menu Acheter).
     * @return les marques (vide si erreur)
     */
    public List<String> listerMarques() {
        List<String> marques = new ArrayList<>();
        WebClient webClient = creerWebClient();

        try {
            HtmlPage page = webClient.getPage("https://www.distinxion.fr/");

            // Chaque marque est un lien <a> dans la liste <ul class="... columns">
            List<HtmlElement> liens = page.getByXPath("//ul[contains(@class,'columns')]/li/a");

            for (HtmlElement lien : liens) {
                String nom = lien.asNormalizedText().replace("\u00A0", " ").trim();

                if (!nom.isEmpty() && !marques.contains(nom)) {
                    marques.add(nom);
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la récupération des marques : " + e.getMessage());
        } finally {
            webClient.close();
        }
        return marques;
    }

    /**
     * Récupère les modèles disponibles pour une marque.
     * <p>
     * Le site n'a pas de liste de modèles par marque : on ouvre la page de la marque
     * (ex : /voitures/bmw) et on lit le modèle dans le lien de chaque annonce
     * (ex : "/voitures/bmw/serie-1/835762" -> "SERIE 1").
     *
     * @param marque la marque choisie (ex : "BMW")
     * @return les modèles triés, ex : ["SERIE 1", "SERIE 3", "X1"] (vide si erreur)
     */
    public List<String> listerModeles(String marque) {
        List<String> modeles = new ArrayList<>();
        WebClient webClient = creerWebClient();

        String marqueUrl = marque.toLowerCase().replace(" ", "-");

        try {
            // Une page affiche 16 annonces : on lit les 5 premières pages pour trouver les modèles
            for (int numPage = 1; numPage <= 5; numPage++) {
                String url = "https://www.distinxion.fr/voitures/" + marqueUrl + "?page=" + numPage;
                HtmlPage page = webClient.getPage(url);

                // Les liens des annonces de cette marque
                List<HtmlElement> liens = page.getByXPath("//a[contains(@href,'/voitures/" + marqueUrl + "/')]");

                // Plus d'annonces : on a lu toutes les pages
                if (liens.isEmpty()) {
                    break;
                }

                for (HtmlElement lien : liens) {
                    // "/voitures/bmw/serie-1/835762" -> après "/voitures/" : "bmw/serie-1/835762"
                    // -> découpé avec "/" : ["bmw", "serie-1", "835762"]
                    String[] morceaux = lien.getAttribute("href").split("/voitures/")[1].split("/");

                    // Un lien d'annonce a 3 morceaux : marque, modèle, numéro
                    if (morceaux.length == 3) {
                        String modele = morceaux[1].replace("-", " ").toUpperCase();
                        if (!modeles.contains(modele)) {
                            modeles.add(modele);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la récupération des modèles : " + e.getMessage());
        } finally {
            webClient.close();
        }
        Collections.sort(modeles);   // ordre alphabétique
        return modeles;
    }
}