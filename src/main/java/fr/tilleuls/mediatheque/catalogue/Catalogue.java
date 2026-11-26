package fr.tilleuls.mediatheque.catalogue;

import fr.tilleuls.mediatheque.model.Document;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Le catalogue des documents de la médiathèque.
 */
public class Catalogue {

    private final List<Document> documents = new ArrayList<>();

    public synchronized void ajouter(Document document) {
        documents.add(document);
    }

    public Optional<Document> parCode(String code) {
        return documents.stream()
                .filter(document -> document.code().equals(code))
                .findFirst();
    }

    /**
     * Recherche par titre, sans tenir compte des majuscules ni des accents.
     *
     * @return au plus {@code maximum} documents, dans l'ordre du catalogue
     */
    public synchronized List<Document> rechercherParTitre(String texte, int maximum) {
        String recherche = sansAccents(texte);
        List<Document> resultats = new ArrayList<>();
        for (Document document : documents) {
            if (sansAccents(document.titre()).contains(recherche)) {
                resultats.add(document);
                if (resultats.size() == maximum) {
                    break;
                }
            }
        }
        return resultats;
    }

    public int taille() {
        return documents.size();
    }

    static String sansAccents(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
