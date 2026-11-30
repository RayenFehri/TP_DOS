package tn.idl.sante;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Stockage en memoire avec des donnees FICTIVES (pas de base de donnees dans cet atelier). */
public class CarnetRepository {

    /** Dossier interne : carnet + consentement de l'employe. */
    public static class Dossier {
        public final String matricule;
        public boolean consentementMedecin;
        public final List<VisiteDto> visites = new ArrayList<>();
        public final List<String> vaccinations = new ArrayList<>();

        Dossier(String matricule, boolean consentementMedecin) {
            this.matricule = matricule;
            this.consentementMedecin = consentementMedecin;
        }
    }

    private final Map<String, Dossier> dossiers = new HashMap<>();

    public CarnetRepository() {
        Dossier a = new Dossier("ING001", true);
        a.visites.add(new VisiteDto("2026-01-15", "ANNUELLE", "Visite de routine", "APTE"));
        a.vaccinations.add("Grippe saisonniere 2025");
        dossiers.put(a.matricule, a);

        Dossier b = new Dossier("ING002", false); // consentement NON donne
        b.visites.add(new VisiteDto("2026-02-03", "REPRISE", "Reprise apres conge", "APTE_AVEC_RESERVES"));
        dossiers.put(b.matricule, b);
    }

    public Dossier trouver(String matricule) {
        return dossiers.get(matricule);
    }
}
