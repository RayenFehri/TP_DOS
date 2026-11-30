package tn.idl.sante;

/** Une visite medicale fictive. Aucun diagnostic : seulement une aptitude. */
public class VisiteDto {
    private String date;
    private String type;
    private String remarque;
    private String aptitude;

    public VisiteDto() { }

    public VisiteDto(String date, String type, String remarque, String aptitude) {
        this.date = date;
        this.type = type;
        this.remarque = remarque;
        this.aptitude = aptitude;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getRemarque() { return remarque; }
    public void setRemarque(String remarque) { this.remarque = remarque; }
    public String getAptitude() { return aptitude; }
    public void setAptitude(String aptitude) { this.aptitude = aptitude; }
}
