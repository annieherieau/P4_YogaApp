package com.openclassrooms.starterjwt.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.io.FileSystemResource;

/** Configure la résolution des propriétés de l’application. */
@Configuration
public class AppConfig {

    /**
     * Ajoute le fichier local {@code .env} aux sources de propriétés utilisées pour résoudre les
     * références de propriétés.
     *
     * @return configurateur de propriétés associé au fichier {@code .env}
     */
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        configurer.setLocation(new FileSystemResource(".env"));
        return configurer;
    }
}
