package com.telepaiement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Compte bancaire ajoute par un client (ecran "Ajouter un compte").
 * Son statut evolue selon la decision (OK / KO) renvoyee lors de la verification.
 */
@Entity
@Table(name = "comptes_bancaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompteBancaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Releve d'identite bancaire (ou IBAN). */
    @Column(nullable = false)
    private String rib;

    /** Nom de la banque. */
    @Column(nullable = false)
    private String banque;

    /** Nom du titulaire du compte. */
    private String titulaire;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutCompte statut = StatutCompte.EN_ATTENTE;

    @Column(name = "date_ajout")
    private LocalDateTime dateAjout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @PrePersist
    public void prePersist() {
        this.dateAjout = LocalDateTime.now();
    }
}
