package com.telepaiement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Corps envoye par la banque a STT (POST /update).
 * Les champs nuls sont omis (chaque etape n'envoie que ce qui la concerne) :
 *  - ACCOUNT  : status = AUTHORIZED | REJECTED (+ rejectionReasonCode si REJECTED)
 *  - PAYMENT  : status = IN_PROGRESS (initiation)
 *             | EXECUTED (+ transactionIdBank)
 *             | REJECTED (+ rejectionReasonCode)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DecisionRequest {

    private String transactionId;
    private String notificationType;     // ACCOUNT / PAYMENT
    private String status;
    private String rejectionReasonCode;  // si REJECTED
    private String transactionIdBank;    // si EXECUTED (PAYMENT)

    // --- Fabriques pratiques ---

    public static DecisionRequest compte(String transactionId, boolean autorise, String rejectionReasonCode) {
        return new DecisionRequest(transactionId, "ACCOUNT",
                autorise ? "AUTHORIZED" : "REJECTED",
                autorise ? null : rejectionReasonCode, null);
    }

    public static DecisionRequest paiementInitiation(String transactionId) {
        return new DecisionRequest(transactionId, "PAYMENT", "IN_PROGRESS", null, null);
    }

    public static DecisionRequest paiementExecute(String transactionId, String transactionIdBank) {
        return new DecisionRequest(transactionId, "PAYMENT", "EXECUTED", null, transactionIdBank);
    }

    public static DecisionRequest paiementRejete(String transactionId, String rejectionReasonCode) {
        return new DecisionRequest(transactionId, "PAYMENT", "REJECTED", rejectionReasonCode, null);
    }
}
