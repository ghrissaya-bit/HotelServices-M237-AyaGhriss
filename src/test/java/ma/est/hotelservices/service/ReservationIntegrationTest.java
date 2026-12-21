
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    private ReservationService reservationService;
    private NotificationService notificationService;
    private Chambre chambre;
    private Demande demande;

    @BeforeEach
    void preparer() {
        notificationService = new NotificationService();

        reservationService = new ReservationService(
                new DisponibiliteService(),
                notificationService
        );

        chambre = new Chambre("CH101", 2);

        demande = new Demande(
                LocalDate.of(2027, 6, 5),
                LocalDate.of(2027, 6, 10),
                2
        );
    }

    @Test
    @DisplayName("Deux clients ne peuvent pas réserver la même chambre aux mêmes dates")
    void deuxClientsNePeuventPasReserverLaMemeChambreAuxMemesDates() {

        Reservation premiere = reservationService.reserver(
                chambre, demande, "C01"
        );

        Reservation deuxieme = reservationService.reserver(
                chambre, demande, "C02"
        );

        assertNotNull(premiere);
        assertNull(deuxieme);

        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Annulation permet une nouvelle réservation")
    void annulationPermetUneNouvelleReservation() {

        Reservation premiere = reservationService.reserver(
                chambre, demande, "C01"
        );

        assertNotNull(premiere);

        boolean annulee = reservationService.annuler(
                premiere.getId(), "C01", false
        );

        assertTrue(annulee);

        Reservation deuxieme = reservationService.reserver(
                chambre, demande, "C02"
        );

        assertNotNull(deuxieme);

        assertEquals(2, reservationService.getReservations().size());
        assertEquals(3, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Consultation respecte les droits des clients et de la réception")
    void consultationRespecteLesDroitsDesClientsEtDeLaReception() {

        Reservation reservationC01 = reservationService.reserver(
                chambre, demande, "C01"
        );

        Chambre chambre2 = new Chambre("CH102", 2);

        Reservation reservationC02 = reservationService.reserver(
                chambre2, demande, "C02"
        );

        assertNotNull(reservationC01);
        assertNotNull(reservationC02);

        // C01 peut consulter sa réservation.
        assertNotNull(reservationService.consulter(
                reservationC01.getId(), "C01", false
        ));

        // C02 ne peut pas consulter la réservation de C01.
        assertNull(reservationService.consulter(
                reservationC01.getId(), "C02", false
        ));

        // La réception peut consulter les deux réservations.
        assertNotNull(reservationService.consulter(
                reservationC01.getId(), "RECEPTION", true
        ));

        assertNotNull(reservationService.consulter(
                reservationC02.getId(), "RECEPTION", true
        ));

        assertEquals(2, reservationService.getReservations().size());
    }
}
