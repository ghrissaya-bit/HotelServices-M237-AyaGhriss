package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /** Crée une notification. */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /** Retourne le destinataire. */
    public String getDestinataire() {
        return destinataire;
    }

    /** Retourne le message. */
    public String getMessage() {
        return message;
    }
}
