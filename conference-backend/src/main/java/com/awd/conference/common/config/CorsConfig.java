package com.awd.conference.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration CORS globale.
 *
 * Le front Angular tourne sur http://localhost:4200 et le backend sur http://localhost:8081 :
 * ce sont deux origines différentes, le navigateur bloque donc les appels HTTP du front
 * tant que le backend n'autorise pas explicitement l'origine du front.
 *
 * Pour les requêtes POST/PUT/DELETE avec un corps JSON, le navigateur envoie d'abord une requête
 * "preflight" OPTIONS : Spring y répond automatiquement grâce à cette configuration.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /** Origines autorisées, séparées par des virgules (voir application.properties). */
    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Location")
                .maxAge(3600);
    }
}
