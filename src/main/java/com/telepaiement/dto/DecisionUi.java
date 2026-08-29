package com.telepaiement.dto;

import lombok.Data;

/** Decision saisie par l'operateur dans le popup. */
@Data
public class DecisionUi {
    private String transactionId;
    private String status;              // AUTHORIZED/REJECTED (ACCOUNT) ou EXECUTED/REJECTED (PAYMENT)
    private String rejectionReasonCode; // si REJECTED
}
