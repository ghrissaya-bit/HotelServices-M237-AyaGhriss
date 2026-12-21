
package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    @DisplayName("Arrivée nulle doit retourner false")
    void arriveeNulleDoitRetournerFalse() {
        Demande demande = new Demande(
                null, LocalDate.of(2027, 6, 12), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Départ nul doit retourner false")
    void departNulDoitRetournerFalse() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Dates égales doivent retourner false")
    void datesEgalesDoiventRetournerFalse() {
        LocalDate date = LocalDate.of(2027, 6, 10);
        Demande demande = new Demande(date, date, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Arrivée après départ doit retourner false")
    void arriveeApresDepartDoitRetournerFalse() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 12),
                LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Arrivée avant départ doit retourner true")
    void arriveeAvantDepartDoitRetournerTrue() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        assertTrue(demande.datesValides());
    }
}
