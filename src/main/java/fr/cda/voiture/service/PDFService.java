package fr.cda.voiture.service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import fr.cda.voiture.model.AnnonceVoiture;

import java.io.IOException;
import java.util.List;

/**
 * Enregistrement des résultats de la recherche dans un fichier PDF.
 */
public class PDFService {

    private String fichier;

    /**
     * @param fichier le chemin du fichier PDF à créer (ex : C:/Users/moi/recherche.pdf)
     */
    public PDFService(String fichier) {
        this.fichier = fichier;
    }

    /**
     * Crée le fichier PDF avec la liste des annonces sous forme de tableau.
     * @param annonces les annonces à enregistrer
     * @throws IOException si le fichier ne peut pas être créé
     */
    public void exporterAnnoncesPDF(List<AnnonceVoiture> annonces) throws IOException {
        // Gestionnaire de l'écriture dans le fichier pdf
        PdfWriter writer = new PdfWriter(this.fichier);
        // Création d'un document avec plusieurs pages
        PdfDocument pdfDoc = new PdfDocument(writer);
        // Création du contenu de la page, en A4 à l'horizontale pour que le tableau tienne
        Document doc = new Document(pdfDoc, PageSize.A4.rotate());

        // Police à largeur fixe (comme une machine à écrire) : toutes les lettres
        // ont la même largeur, donc les colonnes du tableau restent alignées
        PdfFont myFont = PdfFontFactory.createFont(StandardFonts.COURIER);
        doc.setFont(myFont);
        doc.setFontSize(9);

        Paragraph p = new Paragraph("Résultats de la recherche Find'Car \n");
        p.add(donneesAnnonces(annonces));
        doc.add(p);

        // Ferme le doc et finalise le fichier
        doc.close();
    }

    /**
     * Met les annonces en forme dans un tableau de texte.
     *
     * @param annonces les annonces à mettre en forme
     * @return le tableau sous forme de texte
     */
    private String donneesAnnonces(List<AnnonceVoiture> annonces) {
        String ligne = "+-------------+---------------+-----------------+----------+----------+-------+-------------+-------------+-------------+\n";
        String format = "| %-12.12s| %-14.14s| %-16.16s| %-9.9s| %-9.9s| %-6.6s| %-12.12s| %-12.12s| %-12.12s|\n";

        String res = "";
        res += ligne;
        res += String.format(format, "Marque", "Modèle", "Energie", "Kms", "Prix", "Année", "Lieu", "Transmission", "Site");
        res += ligne;
        for (AnnonceVoiture a : annonces) {
            res += String.format(format, a.getMarque(), a.getModele(), a.getEnergie(),
                    a.getKms() + " km", a.getPrix() + " €", a.getAnnee(), a.getLieu(),
                    a.getTransmission(), a.getSite().getLibelle());
        }
        res += ligne;

        return res;
    }
}