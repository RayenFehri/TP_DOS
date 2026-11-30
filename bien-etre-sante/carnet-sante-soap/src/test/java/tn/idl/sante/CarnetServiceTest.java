package tn.idl.sante;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CarnetServiceTest {

    private final CarnetService service = new CarnetService();

    private String code(Executable e) {
        ErreurSanteException ex = assertThrows(ErreurSanteException.class, e::run);
        return ex.getFaultInfo().getCode();
    }

    interface Executable { void run() throws Exception; }

    @Test
    void medecinConsulteAptitude() throws Exception {
        assertEquals("APTE", service.consulterAptitude("ING001", "MEDECIN"));
    }

    @Test
    void rhNeVoitPasLeCarnet() {
        assertEquals("ACCES_REFUSE", code(() -> service.consulterCarnet("ING001", "RH01", "RH")));
    }

    @Test
    void employeLitSonCarnetMaisPasCeluiDesAutres() throws Exception {
        assertEquals("ING001", service.consulterCarnet("ING001", "ING001", "EMPLOYE").getMatricule());
        assertEquals("ACCES_REFUSE", code(() -> service.consulterCarnet("ING001", "ING002", "EMPLOYE")));
    }

    @Test
    void medecinSansConsentementEstRefuse() {
        assertEquals("ACCES_REFUSE", code(() -> service.consulterCarnet("ING002", "MED01", "MEDECIN")));
    }

    @Test
    void matriculeInconnu() {
        assertEquals("INTROUVABLE", code(() -> service.consulterAptitude("ZZZ999", "MEDECIN")));
    }

    @Test
    void ajoutVisiteMetAJourLAptitude() throws Exception {
        service.ajouterVisite("ING001", "MEDECIN", "CONTROLE", "Controle", "INAPTE");
        assertEquals("INAPTE", service.consulterAptitude("ING001", "MEDECIN"));
    }

    @Test
    void aptitudeInvalideEtRoleInterdit() {
        assertEquals("PARAMETRE_INVALIDE",
                code(() -> service.ajouterVisite("ING001", "MEDECIN", "X", "", "MALADE")));
        assertEquals("ACCES_REFUSE",
                code(() -> service.ajouterVisite("ING001", "RH", "X", "", "APTE")));
    }
}
