package fr.tilleuls.mediatheque.reservation;

import fr.tilleuls.mediatheque.emprunt.EmpruntRepository;
import fr.tilleuls.mediatheque.emprunt.ServiceEmprunt;
import fr.tilleuls.mediatheque.model.Adherent;
import fr.tilleuls.mediatheque.model.Document;
import fr.tilleuls.mediatheque.model.Reservation;
import fr.tilleuls.mediatheque.model.StatutReservation;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Réservations de documents. Règles métier : docs/SPEC_RESERVATION.md
 */
public class ServiceReservation {

    private static final int JOURS_POUR_RETIRER = 3;

    private final ReservationRepository reservations;
    private final EmpruntRepository emprunts;
    private final Clock horloge;

    public ServiceReservation(ReservationRepository reservations, EmpruntRepository emprunts, Clock horloge) {
        this.reservations = reservations;
        this.emprunts = emprunts;
        this.horloge = horloge;
    }

    /**
     * US 1 : un adhérent réserve un document.
     *
     * @throws ReservationRefuseeException si la réservation n'est pas possible
     */
    public Reservation reserver(Adherent adherent, Document document) {
        if (!emprunts.estEmprunte(document.code())) {
            throw new ReservationRefuseeException(
                    "Le document " + document.code() + " est disponible en rayon : il peut être emprunté directement");
        }
        if (emprunts.estEmpruntePar(document.code(), adherent.numero())) {
            throw new ReservationRefuseeException(
                    "Vous avez vous-même emprunté le document " + document.code());
        }
        List<Reservation> enCours = reservationsEnCours(adherent);
        if (enCours.stream().anyMatch(r -> r.document().code().equals(document.code()))) {
            throw new ReservationRefuseeException(
                    "Vous avez déjà une réservation en cours sur le document " + document.code());
        }
        int quota = adherent.categorie().quotaReservations();
        if (enCours.size() >= quota) {
            throw new ReservationRefuseeException(
                    "Quota de réservations atteint (" + quota + " au maximum)");
        }
        Reservation reservation = new Reservation(adherent, document, aujourdhui());
        reservations.enregistrer(reservation);
        return reservation;
    }

    /**
     * US 2 : le document vient d'être rendu à l'accueil.
     *
     * @return la réservation mise à disposition, ou vide si personne n'attendait ce document
     */
    public Optional<Reservation> documentRendu(Document document) {
        Optional<Reservation> suivante = premiereEnAttente(document.code());
        suivante.ifPresent(r -> r.mettreADisposition(dateLimiteRetrait(aujourdhui())));
        return suivante;
    }

    /**
     * US 3 : traitement lancé chaque matin par l'accueil.
     *
     * @return les réservations qui viennent d'expirer
     */
    public List<Reservation> expirerReservations() {
        LocalDate aujourdhui = aujourdhui();
        List<Reservation> expirees = new ArrayList<>();
        for (Reservation reservation : reservations.toutes()) {
            if (reservation.statut() == StatutReservation.DISPONIBLE
                    && aujourdhui.isAfter(reservation.dateLimiteRetrait())) {
                reservation.expirer();
                expirees.add(reservation);
                premiereEnAttente(reservation.document().code())
                        .ifPresent(r -> r.mettreADisposition(dateLimiteRetrait(aujourdhui)));
            }
        }
        return expirees;
    }

    private List<Reservation> reservationsEnCours(Adherent adherent) {
        return reservations.deLAdherent(adherent.numero()).stream()
                .filter(r -> r.statut() != StatutReservation.EXPIREE)
                .toList();
    }

    private Optional<Reservation> premiereEnAttente(String codeDocument) {
        return reservations.duDocument(codeDocument).stream()
                .filter(r -> r.statut() == StatutReservation.EN_ATTENTE)
                .findFirst();
    }

    private static LocalDate dateLimiteRetrait(LocalDate depuis) {
        return ServiceEmprunt.premierJourDOuverture(depuis.plusDays(JOURS_POUR_RETIRER));
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
