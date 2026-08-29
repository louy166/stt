package com.telepaiement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Ordre de paiement recu de STT (notification PAYMENT) et son traitement.
 * Reflete le detail renvoye par STT (GET /notification/PAYMENT/{transactionId})
 * ainsi que le cycle initiation -> execution/rejet.
 */
@Entity
@Table(name = "ordres_paiement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrdrePaiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_id", unique = true, nullable = false)
    private String transactionId;

    private String operationType;   // PAYMENT

    private String taxPayerIban;
    private String taxPayerLegalName;
    private String nif;
    private String ntd;
    private String taxPayerPhoneNumber;

    @Column(precision = 15, scale = 2)
    private BigDecimal amount;

    private LocalDateTime operationDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatutPaiement statut = StatutPaiement.NOTIFIE;

    /** Id interne de l'operation cote banque (uniquement si EXECUTED). */
    private String transactionIdBank;

    /** Code motif de rejet (uniquement si REJECTED). */
    private String rejectionReasonCode;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    @Column(name = "genere_dans_fichier")
    @Builder.Default
    private boolean genereDansFichier = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fichier_id")
    private FichierPaiement fichier;

    @PrePersist
    public void prePersist() {
        if (dateReception == null) dateReception = LocalDateTime.now();
    }

    /** Libellé du motif de rejet (pour l'affichage). */
    @Transient
    public String getMotifLibelle() {
        return MotifRejet.libelle(rejectionReasonCode);
    }

    /** Montant formaté en français : "30 000,00 MRU". */
    @Transient
    public String getMontantFormate() {
        if (amount == null) return "—";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(amount) + " MRU";
    }
}
