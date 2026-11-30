package tn.idl.sante;

/** Contenu de l'erreur SOAP (Fault) renvoyee au client. */
public class ErreurInfo {
    private String code;
    private String message;

    public ErreurInfo() { }

    public ErreurInfo(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
