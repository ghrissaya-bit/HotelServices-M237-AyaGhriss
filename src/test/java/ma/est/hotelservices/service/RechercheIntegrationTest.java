
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    private RechercheService rechercheService;
    private ReservationService reservationService;
    private NotificationService notificationService;
    private DisponibiliteService disponibiliteService;

    private Chambre chambre1;
    private Chambre chambre2;
    private Demande demande;
    private List<Chambre> chambres;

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

        chambres = Arrays.asList(chambre1, chambre2);

        demande = new Demande(
                LocalDate.of(2027, 6, 5),
                LocalDate.of(2027, 6, 10),
                2
        );
    }

    // Test 1 : Une chambre réservée ne doit plus apparaître.

    @Test
    @DisplayName("Recherche affiche uniquement les chambres disponibles")
    void rechercheAfficheUniquementLesChambresDisponibles() {

        Reservation reservation = reservationService.reserver(
                chambre1, demande, "C01"
        );

        assertNotNull(reservation);

        List<Chambre> resultat = rechercheService.rechercher(
                chambres,
                demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    // Test 2 : Après annulation, la chambre réapparaît.

    @Test
    @DisplayName("Chambre réapparaît après annulation")
    void chambreReapparaitApresAnnulation() {

        Reservation reservation = reservationService.reserver(
                chambre1, demande, "C01"
        );

        assertNotNull(reservation);

        reservationService.annuler(
                reservation.getId(), "C01", false
        );

        List<Chambre> resultat = rechercheService.rechercher(
                chambres,
                demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(2, resultat.size());
    }
}

