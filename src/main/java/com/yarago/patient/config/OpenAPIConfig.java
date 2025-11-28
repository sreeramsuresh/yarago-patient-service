package com.yarago.patient.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration
 */
@Configuration
public class OpenAPIConfig {

    @Value("${server.port:8082}")
    private String serverPort;

    @Bean
    public OpenAPI patientServiceAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:" + serverPort);
        localServer.setDescription("Patient Service - Local");

        Contact contact = new Contact();
        contact.setName("Yarago Hospital Support");
        contact.setEmail("support@yarago.com");

        License license = new License()
                .name("Proprietary")
                .url("https://yarago.com/license");

        Info info = new Info()
                .title("Patient Service API")
                .version("1.0.0")
                .description("Patient Registration and Management Service with encrypted PII data storage")
                .contact(contact)
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }
}
