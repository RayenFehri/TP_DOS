package tn.idl.sante;

import java.util.ArrayList;
import java.util.List;

/** Carnet de sante fictif d'un employe. */
public class CarnetDto {
    private String matricule;
    private List<VisiteDto> visites = new ArrayList<>();
    private List<String> vaccinations = new ArrayList<>();

    public CarnetDto() { }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public List<VisiteDto> getVisites() { return visites; }
    public void setVisites(List<VisiteDto> visites) { this.visites = visites; }
    public List<String> getVaccinations() { return vaccinations; }
    public void setVaccinations(List<String> vaccinations) { this.vaccinations = vaccinations; }
}
