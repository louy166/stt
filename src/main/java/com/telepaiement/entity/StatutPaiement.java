package com.telepaiement.entity;

/** Cycle de vie d'un ordre de paiement (Section IV de la spec). */
public enum StatutPaiement {
    NOTIFIE,       // notification recue de STT
    IN_PROGRESS,   // initiation envoyee a STT (prise en charge par la banque)
    EXECUTED,      // paiement execute (transactionIdBank fourni)
    REJECTED       // paiement rejete (rejectionReasonCode fourni)
}
