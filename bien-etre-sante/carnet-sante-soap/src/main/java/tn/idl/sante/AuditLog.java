package tn.idl.sante;

import java.time.Instant;

/**
 * Journal d'acces. Ici : affichage console.
 * Dans l'architecture finale, ce message est publie sur Kafka (topic acces.carnet)
 * et consomme par l'Audit Service.
 */
public final class AuditLog {
    private AuditLog() { }

    public static void publier(String evenement, String matricule, String role, String resultat) {
        System.out.printf("{\"evt\":\"%s\",\"matricule\":\"%s\",\"role\":\"%s\",\"resultat\":\"%s\",\"ts\":\"%s\"}%n",
                evenement, matricule, role, resultat, Instant.now());
    }
}
