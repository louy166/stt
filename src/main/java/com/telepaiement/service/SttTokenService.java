package com.telepaiement.service;

import com.telepaiement.config.SttProperties;
import com.telepaiement.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;

/**
 * Obtient et met en cache le token OAuth2 (client_credentials) permettant
 * a la banque d'appeler l'API STT.
 *
 * Flux (spec section II) :
 *   POST {token-url}  (application/x-www-form-urlencoded)
 *     grant_type=client_credentials
 *     client_id=<ADIAS>
 *     client_secret=<ADIAS>
 *   -> { "accessToken": "TOKEN" }   (valable 5 minutes)
 *
 * Le token est reutilise tant qu'il est valide ; il est renouvele
 * un peu avant l'expiration (marge de 30 s).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SttTokenService {

    private static final long MARGE_SECONDES = 30;

    private final SttProperties props;
    private final RestClient rest = RestClient.create();

    private String tokenEnCache;
    private Instant expiration = Instant.EPOCH;

    public synchronized String getToken() {
        if (tokenEnCache != null && Instant.now().isBefore(expiration.minusSeconds(MARGE_SECONDES))) {
            return tokenEnCache;
        }
        return renouveler();
    }

    private String renouveler() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", props.getOauth().getClientId());
        form.add("client_secret", props.getOauth().getClientSecret());

        TokenResponse resp = rest.post()
                .uri(props.getOauth().getTokenUrl())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);

        tokenEnCache = resp != null ? resp.getAccessToken() : null;
        expiration = Instant.now().plusSeconds(props.getOauth().getTokenValiditySeconds());
        log.info("Nouveau token STT obtenu (valable ~{}s).", props.getOauth().getTokenValiditySeconds());
        return tokenEnCache;
    }
}
