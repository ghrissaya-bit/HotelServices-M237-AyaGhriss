package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ChambreTest {

    @Test
    @DisplayName("Numéro nul doit être refusé")
    void numeroNulDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Chambre(null, 2));
    }

    @Test
    @DisplayName("Numéro vide doit être refusé")
    void numeroVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Chambre(" ", 2));
    }

    @ParameterizedTest
    @DisplayName("Capacité non positive doit être refusée")
    @ValueSource(ints = {0, -1})
    void capaciteNonPositiveDoitEtreRefusee(int capacite) {
        assertThrows(IllegalArgumentException.class, () -> new Chambre("CH101", capacite));
    }
}
