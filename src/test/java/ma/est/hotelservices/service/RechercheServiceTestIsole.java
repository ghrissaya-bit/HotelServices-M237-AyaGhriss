
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RechercheServiceTestIsole {

    private final RechercheService service = new RechercheService();

    @Mock
    private DisponibiliteService disponibiliteService;

    @Test
    @DisplayName("Recherche avec Mockito")
    void rechercherAvecMockito() {

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Reservation> reservations = List.of();

        when(disponibiliteService.disponible(ch101, demande, reservations))
                .thenReturn(false);

        when(disponibiliteService.disponible(ch102, demande, reservations))
                .thenReturn(true);

        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102),
                demande,
                reservations,
                disponibiliteService);

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());

        verify(disponibiliteService, times(2))
                .disponible(any(Chambre.class), eq(demande), eq(reservations));
    }
}
