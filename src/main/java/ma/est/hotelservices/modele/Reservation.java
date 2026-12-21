package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Une réservation conservée uniquement en mémoire. */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private StatutReservation statut;

    /** Crée une réservation confirmée. */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this.id = id;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.arrivee = arrivee;
        this.depart = depart;
        this.statut = StatutReservation.CONFIRMEE;
    }

    /** Retourne l'identifiant de la réservation. */
    public String getId() {
        return id;
    }

    /** Retourne l'identifiant du client. */
    public String getIdClient() {
        return idClient;
    }

    /** Retourne le numéro de la chambre réservée. */
    public String getNumeroChambre() {
        return numeroChambre;
    }

    /** Retourne la date d'arrivée. */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /** Retourne la date de départ. */
    public LocalDate getDepart() {
        return depart;
    }

    /** Retourne le statut de la réservation. */
    public StatutReservation getStatut() {
        return statut;
    }

    /** Passe la réservation à l'état annulé. */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    /** Indique si la réservation appartient au client donné. */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /** Les intervalles utilisés sont de la forme [arrivée, départ[. */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /** Indique si la réservation bloque la chambre pour cette demande. */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}
