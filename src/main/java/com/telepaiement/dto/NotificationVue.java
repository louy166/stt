package com.telepaiement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/** Ligne du tableau des notifications (fusionne demandes ACCOUNT et ordres PAYMENT). */
@Data
@AllArgsConstructor
public class NotificationVue {
    private String transactionId;
    private String type;               // ACCOUNT / PAYMENT
    private LocalDateTime date;
    private String statut;
    private boolean pending;           // true = en attente de decision
    private String decision;
    private String rejectionReasonCode;
    private String motifLibelle;
    private String taxPayerIban;
    private String taxPayerLegalName;
    private String nif;
    private String taxPayerPhoneNumber;
    private String ntd;
    private String montantFormate;
    private String transactionIdBank;
}
