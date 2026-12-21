
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {

    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Réservation disponible doit être confirmée et notifiée localement")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNotNull(reservation);

        assertAll(
                () -> assertNotNull(reservation.getId()),

                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut()),
                () -> assertEquals(1, service.getReservations().size()),
                () -> assertEquals(1, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Réservation en conflit ne doit pas être ajoutée")
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Client ne doit pas annuler la réservation d'un autre client")
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Propriétaire doit pouvoir consulter sa réservation")
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Identifiant client vide doit être refusé")
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));

        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Identifiant client nul doit être refusé")
    void identifiantClientNulDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));

        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Autre client ne doit pas consulter la réservation")
    void autreClientNeDoitPasConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        assertNull(resultat);
    }

    @Test
    @DisplayName("Réception doit pouvoir consulter la réservation")
    void receptionDoitPouvoirConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Réservation inexistante ne doit pas être consultée")
    void reservationInexistanteNeDoitPasEtreConsultee() {
        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    @DisplayName("Propriétaire doit pouvoir annuler sa réservation")
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Réception doit pouvoir annuler la réservation")
    void receptionDoitPouvoirAnnulerLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        assertTrue(resultat);
        assertEquals(StatutReservation.ANNULEE, reservation.getStatut());
    }

    @Test
    @DisplayName("Réservation déjà annulée ne doit pas être annulée une deuxième fois")
    void reservationDejaAnnuleeNeDoitPasEtreAnnuleeUneDeuxiemeFois() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        service.annuler(reservation.getId(), "C01", false);
        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertFalse(resultat);
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Réservation inexistante ne doit pas être annulée")
    void reservationInexistanteNeDoitPasEtreAnnulee() {
        assertFalse(service.annuler("R99", "C01", false));
    }

    @Test
    @DisplayName("Chambre nulle ne doit pas être réservée")
    void chambreNulleNeDoitPasEtreReservee() {
        assertNull(service.reserver(null, demande(5, 10, 2), "C01"));
    }

    @Test
    @DisplayName("Demande nulle ne doit pas être réservée")
    void demandeNulleNeDoitPasEtreReservee() {
        assertNull(service.reserver(chambre, null, "C01"));
    }

    @Test
    @DisplayName("Identifiant égal mais non identique doit être retrouvé")
    void identifiantEgalMaisNonIdentiqueDoitEtreRetrouve() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        String copie = new String(reservation.getId());

        assertSame(reservation, service.consulter(copie, "C01", false));
    }

    @Test
    @DisplayName("Annulation par la réception doit notifier le client")
    void annulationParLaReceptionDoitNotifierLeClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        service.annuler(reservation.getId(), "REC01", true);

        assertEquals("C01",
                notificationService.getNotifications().get(1).getDestinataire());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                personnes);
    }
}
