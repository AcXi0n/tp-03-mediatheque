package fr.tilleuls.mediatheque.model;

/**
 * Catégorie d'adhérent. Le quota est le nombre maximum d'emprunts simultanés.
 * Le quota de réservations est le nombre maximum de réservations en cours.
 */
public enum Categorie {
    ADULTE(5, 3),
    ETUDIANT(8, 3),
    ENFANT(3, 1);

    private final int quota;
    private final int quotaReservations;

    Categorie(int quota, int quotaReservations) {
        this.quota = quota;
        this.quotaReservations = quotaReservations;
    }

    public int quotaReservations() {
        return quotaReservations;
    }

    public int quota() {
        return quota;
    }
}
