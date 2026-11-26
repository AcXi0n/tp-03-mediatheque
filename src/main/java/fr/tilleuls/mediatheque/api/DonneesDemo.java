package fr.tilleuls.mediatheque.api;

import fr.tilleuls.mediatheque.catalogue.Catalogue;
import fr.tilleuls.mediatheque.emprunt.EmpruntRepository;
import fr.tilleuls.mediatheque.model.Adherent;
import fr.tilleuls.mediatheque.model.Categorie;
import fr.tilleuls.mediatheque.model.Document;
import fr.tilleuls.mediatheque.model.Emprunt;
import fr.tilleuls.mediatheque.model.TypeDocument;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jeu de données de démonstration, chargé au démarrage. Voir docs/API.md.
 */
public final class DonneesDemo {

    private static final List<String> SUJETS = List.of(
            "Le jardin", "La maison", "Le voyage", "La nuit", "Le secret", "La rivière", "Le chemin",
            "La forêt", "Le dernier été", "La lettre", "Le silence", "La mémoire", "Le phare", "La route");
    private static final List<String> COMPLEMENTS = List.of(
            "des étoiles", "du marais", "d'hiver", "de Lucie", "sans retour", "aux oiseaux",
            "des Tilleuls", "de minuit", "du vieux port", "en Bretagne", "des oubliés", "de papier");

    private DonneesDemo() {
    }

    public static Map<String, Adherent> adherents() {
        Map<String, Adherent> adherents = new LinkedHashMap<>();
        for (Adherent adherent : List.of(
                new Adherent("A-0001", "Mme Dupont", Categorie.ADULTE),
                new Adherent("A-0002", "M. Petit", Categorie.ADULTE),
                new Adherent("A-0003", "Mme Leroy", Categorie.ADULTE),
                new Adherent("E-0001", "Léa Martin", Categorie.ENFANT),
                new Adherent("S-0001", "Hugo Bernard", Categorie.ETUDIANT))) {
            adherents.put(adherent.numero(), adherent);
        }
        return adherents;
    }

    /**
     * Les quatre documents « connus » de docs/API.md, puis environ 100 000 documents générés.
     */
    public static Catalogue catalogue() {
        Catalogue catalogue = new Catalogue();
        catalogue.ajouter(new Document("L-00001", "Les Misérables", TypeDocument.LIVRE));
        catalogue.ajouter(new Document("L-00002", "Le Petit Prince", TypeDocument.LIVRE));
        catalogue.ajouter(new Document("B-00001", "Astérix chez les Bretons", TypeDocument.BD));
        catalogue.ajouter(new Document("V-00001", "Le Voyage de Chihiro", TypeDocument.DVD));
        int numero = 0;
        for (int tome = 1; numero < 100_000; tome++) {
            for (String sujet : SUJETS) {
                for (String complement : COMPLEMENTS) {
                    numero++;
                    TypeDocument type = numero % 10 == 0 ? TypeDocument.DVD : numero % 4 == 0 ? TypeDocument.BD : TypeDocument.LIVRE;
                    String code = type.name().charAt(0) + "-" + String.format("%05d", 10_000 + numero);
                    catalogue.ajouter(new Document(code, sujet + " " + complement + ", tome " + tome, type));
                }
            }
        }
        return catalogue;
    }

    /**
     * Les emprunts en cours au démarrage : Mme Dupont a « Les Misérables »,
     * Hugo Bernard a « Astérix chez les Bretons ».
     */
    public static void empruntsEnCours(EmpruntRepository emprunts, Map<String, Adherent> adherents, Catalogue catalogue) {
        LocalDate debut = LocalDate.now().minusDays(7);
        emprunts.enregistrer(new Emprunt(adherents.get("A-0001"), catalogue.parCode("L-00001").orElseThrow(),
                debut, debut.plusDays(21)));
        emprunts.enregistrer(new Emprunt(adherents.get("S-0001"), catalogue.parCode("B-00001").orElseThrow(),
                debut, debut.plusDays(14)));
    }
}
