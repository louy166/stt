package com.telepaiement.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** Detail d'un compte renvoye par STT (GET /notification/ACCOUNT/{transactionId}). */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DetailCompteResponse {
    private String transactionId;
    private String operationType;
    private String taxPayerIban;
    private String taxPayerLegalName;
    private String nif;
    private String taxPayerPhoneNumber;
    private String operationDate;   // ex: 2022-12-13T19:20:45.274
}
