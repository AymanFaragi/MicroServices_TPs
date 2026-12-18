package com.example.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;

@Configuration
public class ClientConfig {

    @Bean
    Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.example.commandes.wsdl");
        return marshaller;
    }

    @Bean
    Wss4jSecurityInterceptor securityInterceptor(@Value("${ws.security.client1.password}") String motDePasse) {
        Wss4jSecurityInterceptor interceptor = new Wss4jSecurityInterceptor();
        interceptor.setSecurementActions("Timestamp UsernameToken");
        interceptor.setSecurementUsername("client1");
        interceptor.setSecurementPassword(motDePasse);
        return interceptor;
    }

    @Bean
    WebServiceTemplate template(Jaxb2Marshaller marshaller, Wss4jSecurityInterceptor securityInterceptor) {
        WebServiceTemplate template = new WebServiceTemplate(marshaller);
        template.setDefaultUri("http://localhost:8080/ws");
        template.setInterceptors(new ClientInterceptor[]{securityInterceptor});
        return template;
    }
}
