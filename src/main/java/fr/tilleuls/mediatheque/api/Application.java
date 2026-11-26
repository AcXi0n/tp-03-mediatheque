package fr.tilleuls.mediatheque.api;

import fr.tilleuls.mediatheque.catalogue.Catalogue;
import fr.tilleuls.mediatheque.emprunt.EmpruntRepository;
import fr.tilleuls.mediatheque.emprunt.EmpruntRepositoryEnMemoire;
import fr.tilleuls.mediatheque.emprunt.ServiceEmprunt;
import fr.tilleuls.mediatheque.model.Adherent;
import fr.tilleuls.mediatheque.reservation.ReservationRepository;
import fr.tilleuls.mediatheque.reservation.ReservationRepositoryEnMemoire;
import fr.tilleuls.mediatheque.reservation.ServiceReservation;

import java.io.IOException;
import java.time.Clock;
import java.util.Map;

/**
 * Démarre l'API sur le port 8080, ou sur celui de la variable d'environnement PORT.
 * Les données sont en mémoire : elles repartent de zéro à chaque démarrage.
 */
public final class Application {

    private Application() {
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Clock horloge = Clock.systemDefaultZone();

        Map<String, Adherent> adherents = DonneesDemo.adherents();
        Catalogue catalogue = DonneesDemo.catalogue();
        EmpruntRepository emprunts = new EmpruntRepositoryEnMemoire();
        ReservationRepository reservations = new ReservationRepositoryEnMemoire();
        DonneesDemo.empruntsEnCours(emprunts, adherents, catalogue);

        ServeurApi api = new ServeurApi(port, catalogue, adherents, emprunts, reservations,
                new ServiceEmprunt(emprunts, horloge),
                new ServiceReservation(reservations, emprunts, horloge));
        api.demarrer();
        System.out.println("API de la médiathèque démarrée sur http://localhost:" + api.port()
                + " (" + catalogue.taille() + " documents)");
    }
}
