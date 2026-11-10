package com.example.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

@Configuration
public class ClientConfig {

    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        // package des classes generees par JAXB
        marshaller.setContextPath("com.example.soap.student");
        return marshaller;
    }

    @Bean
    public StudentClient studentClient(Jaxb2Marshaller marshaller,
                                       @Value("${soap.service.url}") String serviceUrl) {
        StudentClient client = new StudentClient();
        client.setDefaultUri(serviceUrl);
        client.setMarshaller(marshaller);
        client.setUnmarshaller(marshaller);
        return client;
    }
}
