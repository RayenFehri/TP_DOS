package tn.idl.sante;

import jakarta.xml.ws.WebFault;

/**
 * Erreur metier transformee en SOAP Fault.
 * Codes : ACCES_REFUSE, INTROUVABLE, PARAMETRE_INVALIDE.
 */
@WebFault(name = "ErreurSante", targetNamespace = CarnetService.NS)
public class ErreurSanteException extends Exception {
    private final ErreurInfo faultInfo;

    public ErreurSanteException(String message, ErreurInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public ErreurSanteException(String code, String message) {
        this(message, new ErreurInfo(code, message));
    }

    public ErreurInfo getFaultInfo() { return faultInfo; }
}
