package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /** Indique si la chambre peut accepter la demande. */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        return demandeAcceptable(chambre, demande)
                && capaciteSuffisante(chambre, demande)
                && !enConflit(chambre, demande, reservations);
    }

    private boolean demandeAcceptable(Chambre chambre, Demande demande) {
        return chambre != null && demande != null && demande.datesValides();
    }

    private boolean capaciteSuffisante(Chambre chambre, Demande demande) {
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    private boolean enConflit(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (reservations == null) {
            return false;
        }
        return reservations.stream()
                .anyMatch(reservation -> reservation.estEnConflit(chambre, demande));
    }
}
