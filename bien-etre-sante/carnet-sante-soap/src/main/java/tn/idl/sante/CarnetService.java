package tn.idl.sante;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Carnet Sante Service (SOAP).
 *
 * ATTENTION : le parametre "role" est SIMULE pour l'atelier. Ce n'est PAS une
 * authentification. Dans le projet complet, le role vient du jeton JWT verifie
 * par la passerelle et par l'Auth Service.
 *
 * Regles : EMPLOYE lit son propre carnet ; MEDECIN lit (si consentement) et ecrit ;
 * RH voit uniquement l'aptitude. Aucun diagnostic, aucune prescription.
 */
@WebService(serviceName = "CarnetSanteService", targetNamespace = CarnetService.NS)
public class CarnetService {

    public static final String NS = "http://sante.idl.tn/";
    private static final List<String> APTITUDES = List.of("APTE", "INAPTE", "APTE_AVEC_RESERVES");

    private final CarnetRepository repo;

    public CarnetService() {
        this(new CarnetRepository());
    }

    public CarnetService(CarnetRepository repo) {
        this.repo = repo;
    }

    /** Retourne la derniere aptitude (APTE, INAPTE, ...). Reserve au MEDECIN et au RH. */
    @WebMethod
    @WebResult(name = "aptitude")
    public String consulterAptitude(
            @WebParam(name = "matricule") String matricule,
            @WebParam(name = "role") String role) throws ErreurSanteException {
        String r = exiger(role, "role");
        exiger(matricule, "matricule");
        if (!r.equals("MEDECIN") && !r.equals("RH")) {
            refuser("consulterAptitude", matricule, r);
        }
        CarnetRepository.Dossier d = dossier(matricule);
        AuditLog.publier("acces.aptitude", matricule, r, "OK");
        if (d.visites.isEmpty()) {
            return "NON_EVALUE";
        }
        return d.visites.get(d.visites.size() - 1).getAptitude();
    }

    /** Retourne le carnet complet. EMPLOYE (le sien) ou MEDECIN (avec consentement). */
    @WebMethod
    @WebResult(name = "carnet")
    public CarnetDto consulterCarnet(
            @WebParam(name = "matricule") String matricule,
            @WebParam(name = "demandeur") String demandeur,
            @WebParam(name = "role") String role) throws ErreurSanteException {
        String r = exiger(role, "role");
        exiger(matricule, "matricule");
        exiger(demandeur, "demandeur");
        CarnetRepository.Dossier d = dossier(matricule);

        boolean autorise = switch (r) {
            case "EMPLOYE" -> demandeur.equalsIgnoreCase(matricule);
            case "MEDECIN" -> d.consentementMedecin;
            default -> false;
        };
        if (!autorise) {
            refuser("consulterCarnet", matricule, r);
        }
        AuditLog.publier("acces.carnet", matricule, r, "OK");

        CarnetDto c = new CarnetDto();
        c.setMatricule(d.matricule);
        c.setVisites(new ArrayList<>(d.visites));
        c.setVaccinations(new ArrayList<>(d.vaccinations));
        return c;
    }

    /** Ajoute une visite. Reserve au MEDECIN. L'aptitude doit etre une valeur controlee. */
    @WebMethod
    @WebResult(name = "visite")
    public VisiteDto ajouterVisite(
            @WebParam(name = "matricule") String matricule,
            @WebParam(name = "role") String role,
            @WebParam(name = "type") String type,
            @WebParam(name = "remarque") String remarque,
            @WebParam(name = "aptitude") String aptitude) throws ErreurSanteException {
        String r = exiger(role, "role");
        exiger(matricule, "matricule");
        exiger(type, "type");
        String apt = exiger(aptitude, "aptitude");
        if (!r.equals("MEDECIN")) {
            refuser("ajouterVisite", matricule, r);
        }
        if (!APTITUDES.contains(apt)) {
            throw new ErreurSanteException("PARAMETRE_INVALIDE",
                    "aptitude doit etre parmi " + APTITUDES);
        }
        CarnetRepository.Dossier d = dossier(matricule);
        VisiteDto v = new VisiteDto(LocalDate.now().toString(), type.trim(),
                remarque == null ? "" : remarque.trim(), apt);
        d.visites.add(v);
        AuditLog.publier("ecriture.visite", matricule, r, "OK");
        return v;
    }

    // ---------- utilitaires ----------

    private String exiger(String valeur, String nom) throws ErreurSanteException {
        if (valeur == null || valeur.isBlank()) {
            throw new ErreurSanteException("PARAMETRE_INVALIDE", nom + " est obligatoire");
        }
        String v = valeur.trim();
        return nom.equals("role") ? v.toUpperCase() : v;
    }

    private CarnetRepository.Dossier dossier(String matricule) throws ErreurSanteException {
        CarnetRepository.Dossier d = repo.trouver(matricule.trim().toUpperCase());
        if (d == null) {
            throw new ErreurSanteException("INTROUVABLE", "Aucun dossier pour " + matricule);
        }
        return d;
    }

    private void refuser(String operation, String matricule, String role) throws ErreurSanteException {
        AuditLog.publier("acces.refuse." + operation, matricule, role, "REFUSE");
        throw new ErreurSanteException("ACCES_REFUSE", "Acces refuse pour le role " + role);
    }
}
