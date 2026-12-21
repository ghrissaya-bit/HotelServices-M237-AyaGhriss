
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Chambre nulle doit être refusée")
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);
        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    @DisplayName("Demande nulle doit être refusée")
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    @DisplayName("Liste vide doit rendre la chambre disponible")
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);
        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    @DisplayName("Départ et arrivée le même jour ne doivent pas entrer en conflit")
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);
        assertTrue(service.disponible(chambre, demande, List.of(reservation)));
    }

    @Test
    @DisplayName("Deux nuits communes doivent provoquer un refus")
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);
        assertFalse(service.disponible(chambre, demande, List.of(reservation)));
    }

    @ParameterizedTest
    @DisplayName("Capacité invalide doit être refusée")
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int personnes) {
        Demande demande = demande(8, 12, personnes);
        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @ParameterizedTest
    @DisplayName("Dates invalides doivent être refusées")
    @CsvSource({
            "10, 10",
            "12, 10"
    })
    void datesInvalidesDoiventEtreRefusees(int arrivee, int depart) {
        Demande demande = demande(arrivee, depart, 2);
        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    @DisplayName("Arrivée nulle doit être refusée")
    void arriveeNulleDoitEtreRefusee() {
        Demande demande = new Demande(null,
                LocalDate.of(2027, 6, 12), 2);
        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    @DisplayName("Départ nul doit être refusé")
    void departNulDoitEtreRefuse() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8), null, 2);
        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @ParameterizedTest
    @DisplayName("Vérifier limites et chevauchement")
    @CsvSource({
            "2, 5, true",
            "10, 12, true",
            "8, 12, false",
            "4, 11, false"
    })
    void verifierLimitesEtChevauchement(
            int arrivee, int depart, boolean resultatAttendu) {

        Reservation reservation = reservation(5, 10);
        Demande demande = demande(arrivee, depart, 2);

        assertTrue(
                service.disponible(chambre, demande, List.of(reservation))
                        == resultatAttendu);
    }

    @Test
    @DisplayName("Liste réservations nulle doit rendre la chambre disponible")
    void listeReservationsNulleDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);
        assertTrue(service.disponible(chambre, demande, null));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation(
                "R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}
