package fr.cda.voiture.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service d'autocomplétion des villes, basé sur l'API de géocodage de la Géoplateforme (IGN).
 * <p>
 * Utilisé par le champ "Lieu" de la fenêtre de recherche pour proposer
 * des communes au fur et à mesure de la saisie.
 * </p>
 */
public class GeoService {

    private static final Logger LOGGER = Logger.getLogger(GeoService.class.getName());

    // un seul client HTTP partagé par toutes les requêtes (réutilise les connexions)
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    /**
     * Recherche les communes correspondant au début de saisie de l'utilisateur.
     *
     * @param recherche texte saisi (3 caractères minimum)
     * @return 5 propositions maximum au format "Ville CodePostal",
     * ou une liste vide si la saisie est trop courte
     * @throws URISyntaxException   si l'url de l'API est invalide
     * @throws IOException          si l'API est injoignable
     * @throws InterruptedException si la requête est annulée (nouvelle frappe de l'utilisateur)
     */
    public List<String> rechercher(String recherche) throws URISyntaxException, IOException, InterruptedException {
        if (recherche == null || recherche.trim().length() < 3) {
            return Collections.emptyList();
        }

        // permet de gérer les espaces et les accents dans l'URL
        String rechercheEncodee = URLEncoder.encode(recherche, StandardCharsets.UTF_8);

        HttpRequest requete = HttpRequest.newBuilder()
                .uri(new URI("https://data.geopf.fr/geocodage/search/?q=" + rechercheEncodee +
                        "&type=municipality&autocomplete=1&limit=5"))
                .GET()
                .build();

        HttpResponse<String> reponseHttp = CLIENT.send(requete, HttpResponse.BodyHandlers.ofString());

        // Jackson permet de traiter facilement le JSON
        // readTree définit la racine du json retourné par l'API
        JsonNode root = new ObjectMapper().readTree(reponseHttp.body());

        // on stocke les différentes villes trouvées dans une liste
        List<String> reponse = new ArrayList<>();
        // les résultats sont dans le tableau "features"
        // path() au lieu de get() : pas de NullPointerException si la clé est absente (erreur de l'API)
        JsonNode features = root.path("features");

        if (features.isArray()) {
            if (features.isEmpty()) {
                LOGGER.fine("Aucune ville trouvée");
            }
            // on parcourt tous les résultats trouvés
            for (JsonNode feature : features) {
                // feature.properties.label --> nom de la ville
                String labelVille = feature.path("properties").path("label").asText();
                String postCode = feature.path("properties").path("postcode").asText();
                reponse.add(labelVille + " " + postCode);
            }
        }

        return reponse;
    }
}