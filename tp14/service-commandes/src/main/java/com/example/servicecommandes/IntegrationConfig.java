package com.example.servicecommandes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.http.dsl.Http;

@Configuration
public class IntegrationConfig {

    @Bean
    IntegrationFlow fluxVersIntegration(@Value("${integration.url}") String url) {
        return IntegrationFlow.from("commandeInput")
                .handle(Http.outboundGateway(url)
                        .httpMethod(HttpMethod.POST)
                        .expectedResponseType(Confirmation.class))
                .get();
    }
}
