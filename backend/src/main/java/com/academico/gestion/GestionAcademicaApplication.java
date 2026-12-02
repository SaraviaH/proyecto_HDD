package com.academico.gestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GestionAcademicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionAcademicaApplication.class, args);
    }
}
