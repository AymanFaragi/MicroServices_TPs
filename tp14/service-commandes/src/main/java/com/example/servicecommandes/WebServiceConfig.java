package com.example.servicecommandes;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;
import org.springframework.ws.soap.security.wss4j2.callback.SimplePasswordValidationCallbackHandler;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWs
public class WebServiceConfig extends WsConfigurerAdapter {

    private static final String NS = "http://example.com/commandes";

    @Value("${ws.security.client1.password}")
    private String motDePasseClient1;

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext ctx) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(ctx);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "commandes")
    public DefaultWsdl11Definition commandes(@Qualifier("commandesSchema") XsdSchema commandesSchema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("CommandesPort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace(NS);
        definition.setSchema(commandesSchema);
        return definition;
    }

    @Bean
    public XsdSchema commandesSchema() {
        return new SimpleXsdSchema(new ClassPathResource("commandes.xsd"));
    }

    @Bean(name = "commandes-v2")
    public DefaultWsdl11Definition commandesV2(XsdSchema commandesV2Schema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("CommandesPortV2");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace("http://example.com/commandes/v2");
        definition.setSchema(commandesV2Schema);
        return definition;
    }

    @Bean
    public XsdSchema commandesV2Schema() {
        return new SimpleXsdSchema(new ClassPathResource("commandes-v2.xsd"));
    }

    @Bean
    public SimplePasswordValidationCallbackHandler callbackHandler() {
        SimplePasswordValidationCallbackHandler handler = new SimplePasswordValidationCallbackHandler();
        handler.setUsersMap(Map.of("client1", motDePasseClient1));
        return handler;
    }

    @Bean
    public Wss4jSecurityInterceptor securityInterceptor() {
        Wss4jSecurityInterceptor interceptor = new Wss4jSecurityInterceptor();
        interceptor.setValidationActions("Timestamp UsernameToken");
        interceptor.setValidationCallbackHandler(callbackHandler());
        return interceptor;
    }

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        interceptors.add(securityInterceptor());
    }
}
