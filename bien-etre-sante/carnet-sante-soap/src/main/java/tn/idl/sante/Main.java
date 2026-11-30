package tn.idl.sante;

import jakarta.xml.ws.Endpoint;

/** Publie le service SOAP et affiche l'adresse du WSDL. */
public class Main {
    public static void main(String[] args) {
        // Adresse publiee dans le WSDL. Dans Docker : http://carnet:8003/services/carnet
        String adresse = System.getenv().getOrDefault("CARNET_ADDRESS",
                "http://localhost:8003/services/carnet");
        Endpoint.publish(adresse, new CarnetService());
        System.out.println("Service publie : " + adresse);
        System.out.println("WSDL : " + adresse + "?wsdl");
    }
}
