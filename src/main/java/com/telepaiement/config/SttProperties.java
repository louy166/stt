package com.telepaiement.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration de l'acces a l'API STT (prefixe "stt" dans application.properties).
 */
@Component
@ConfigurationProperties(prefix = "stt")
@Data
public class SttProperties {

    /** Mode simulation : aucun appel HTTP reel vers STT. */
    private boolean mock = true;

    /** URL de base de l'API STT (mode reel). */
    private String baseUrl = "http://localhost:9090";

    private Oauth oauth = new Oauth();

    /** Parametres OAuth2 client_credentials (identifiants communiques par ADIAS). */
    @Data
    public static class Oauth {
        private String tokenUrl = "http://localhost:9090/oauth/token";
        private String clientId = "CLIENT_ID_ADIAS";
        private String clientSecret = "CLIENT_SECRET_ADIAS";
        /** Duree de validite du token en secondes (5 minutes par defaut). */
        private long tokenValiditySeconds = 300;
    }
}
