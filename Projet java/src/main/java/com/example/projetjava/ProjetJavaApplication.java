package com.example.projetjava;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principale du projet Spring Boot.
 * @SpringBootApplication active :
 *  - Le scan des composants (controller, repository, config…)
 *  - L’auto-configuration Spring Boot
 */
@SpringBootApplication
public class ProjetJavaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjetJavaApplication.class, args);
    }
}

