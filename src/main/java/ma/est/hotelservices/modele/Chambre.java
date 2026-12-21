package ma.est.hotelservices.modele;

/** Une chambre identifiée par son numéro et sa capacité. */
public class Chambre {
    private final String numero;
    private final int capacite;

    /** Crée une chambre avec un numéro non vide et une capacité positive. */
    public Chambre(String numero, int capacite) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Le numéro de chambre est obligatoire.");
        }
        if (capacite <= 0) {
            throw new IllegalArgumentException("La capacité doit être strictement positive.");
        }
        this.numero = numero;
        this.capacite = capacite;
    }

    /** Retourne le numéro de la chambre. */
    public String getNumero() {
        return numero;
    }

    /** Retourne la capacité de la chambre. */
    public int getCapacite() {
        return capacite;
    }
}
