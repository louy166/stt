package com.telepaiement.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** Reponse du serveur d'autorisation STT : { "accessToken": "TOKEN" }. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse {
    private String accessToken;
}
