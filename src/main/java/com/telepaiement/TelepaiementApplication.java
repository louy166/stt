package com.telepaiement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Point d'entree de l'application (systeme de la banque / IF).
 * Lancer cette classe demarre le serveur (par defaut http://localhost:8080).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class TelepaiementApplication {

    public static void main(String[] args) {
        SpringApplication.run(TelepaiementApplication.class, args);
    }
}
