package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /** Retourne les chambres disponibles pour la demande. */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (chambres == null || disponibiliteService == null) {
            return resultat;
        }

        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    /**
     * Convertit un texte en capacité.
     * Retourne 0 (capacité invalide, refusée ensuite) si le texte n'est pas un entier.
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
