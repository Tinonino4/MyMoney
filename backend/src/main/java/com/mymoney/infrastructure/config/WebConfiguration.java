package com.mymoney.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración Web de Spring MVC.
 * Habilita el versionado de API nativo de Spring Framework 7.x.
 */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        // Configuración nativa de Spring Framework 7.x
        configurer.setDefaultVersion("1");
        configurer.useRequestHeader("X-API-Version");
    }
}
