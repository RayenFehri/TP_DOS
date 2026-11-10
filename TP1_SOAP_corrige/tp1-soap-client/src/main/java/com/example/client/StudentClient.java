package com.example.client;

import com.example.soap.student.StudentDetailsRequest;
import com.example.soap.student.StudentDetailsResponse;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

/**
 * Client SOAP : envoie une requete au service et retourne la reponse.
 */
public class StudentClient extends WebServiceGatewaySupport {

    public StudentDetailsResponse getStudent(String name) {
        StudentDetailsRequest request = new StudentDetailsRequest();
        request.setName(name);
        return (StudentDetailsResponse) getWebServiceTemplate().marshalSendAndReceive(request);
    }
}
