package com.telepaiement.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;

/** Detail d'un ordre de paiement renvoye par STT (GET /notification/PAYMENT/{transactionId}). */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DetailPaiementResponse {
    private String transactionId;
    private String operationType;      // PAYMENT
    private String taxPayerIban;
    private String taxPayerLegalName;
    private String nif;
    private String ntd;
    private String taxPayerPhoneNumber;
    private BigDecimal amount;
    private String operationDate;      // ex: 2022-12-13T19:20:45.274
}
