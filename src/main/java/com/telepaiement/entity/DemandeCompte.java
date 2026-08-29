package com.telepaiement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Demande d'ajout de compte recue de STT (notification) et son traitement.
 * Reflete les donnees renvoyees par STT (GET /notification/ACCOUNT/{transactionId})
 * ainsi que la decision de la banque.
 */
@Entity
@Table(name = "demandes_compte")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeCompte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_id", unique = true, nullable = false)
    private String transactionId;

    private String operationType;        // ACCOUNT

    private String taxPayerIban;
    private String taxPayerLegalName;
    private String nif;
    private String taxPayerPhoneNumber;
    private LocalDateTime operationDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatutDemande statut = StatutDemande.RECUE;

    /** Decision envoyee a STT : AUTHORIZED ou REJECTED. */
    private String decision;

    /** Code motif de rejet (uniquement si REJECTED). */
    private String rejectionReasonCode;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    @PrePersist
    public void prePersist() {
        if (dateReception == null) dateReception = LocalDateTime.now();
    }

    /** Libellé du motif de rejet (pour l'affichage). */
    @Transient
    public String getMotifLibelle() {
        return StatutDemande.RECUE == statut ? null : com.telepaiement.entity.MotifRejet.libelle(rejectionReasonCode);
    }
}
