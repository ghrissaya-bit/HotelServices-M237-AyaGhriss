
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

    private ReservationService reservationService;
    private RechercheService rechercheService;
    private DisponibiliteService disponibiliteService;
    private NotificationService notificationService;

    private Chambre chambre1;
    private Chambre chambre2;
    private Demande demande;

    @BeforeEach
    void preparer() {
        notificationService = new NotificationService();
        disponibiliteService = new DisponibiliteService();

        reservationService = new ReservationService(
                disponibiliteService,
                notificationService
        );

        rechercheService = new RechercheService();

        chambre1 = new Chambre("CH101", 2);
        chambre2 = new Chambre("CH102", 4);

        demande = new Demande(
                LocalDate.of(2027, 6, 5),
                LocalDate.of(2027, 6, 10),
                2
        );
    }

    // Test 1 : Parcours complet du client et de la réception.

    @Test
    @DisplayName("Parcours complet client et réception")
    void parcoursCompletClientEtReception() {

        List<Chambre> chambres = List.of(chambre1, chambre2);

        List<Chambre> resultats = rechercheService.rechercher(
                chambres, demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(2, resultats.size());

        Reservation reservation = reservationService.reserver(
                chambre1, demande, "C01"
        );

        assertNotNull(reservation);

        assertNotNull(reservationService.consulter(
                reservation.getId(), "C01", false
        ));

        assertNull(reservationService.consulter(
                reservation.getId(), "C02", false
        ));

        assertNotNull(reservationService.consulter(
                reservation.getId(), "RECEPTION", true
        ));

        assertTrue(reservationService.annuler(
                reservation.getId(), "C01", false
        ));

        assertEquals(2, notificationService.getNotifications().size());
    }

    // Test 2 : Une saisie invalide puis une chambre alternative.

    @Test
    @DisplayName("Saisie invalide et recherche chambre alternative")
    void saisieInvalideEtRechercheChambreAlternative() {

        int capaciteInvalide =
                rechercheService.convertirCapacite("abc");

        assertEquals(0, capaciteInvalide);

        Chambre petiteChambre = new Chambre("CH103", 1);
        Chambre grandeChambre = new Chambre("CH104", 4);

        List<Chambre> chambres = List.of(
                petiteChambre, grandeChambre
        );

        List<Chambre> resultats = rechercheService.rechercher(
                chambres,
                demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(1, resultats.size());
        assertEquals("CH104", resultats.get(0).getNumero());
    }

    // Test 3 : Recherche dans 500 chambres en moins de 100 ms.

    @Test
    @DisplayName("Recherche de 500 chambres en moins de 100 ms")
    void rechercheDe500ChambresEnMoinsDe100ms() {

        List<Chambre> chambres = new ArrayList<>();

        for (int i = 1; i <= 500; i++) {
            chambres.add(new Chambre("CH" + i, 2));
        }

        // Premier appel pour préparer la recherche.
        rechercheService.rechercher(
                chambres, demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        long debut = System.nanoTime();

        List<Chambre> resultats = rechercheService.rechercher(
                chambres, demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        long dureeMs =
                (System.nanoTime() - debut) / 1_000_000;

        assertEquals(500, resultats.size());
        assertTrue(dureeMs < 100,
                "La recherche a dépassé 100 ms : " + dureeMs + " ms");
    }
}

