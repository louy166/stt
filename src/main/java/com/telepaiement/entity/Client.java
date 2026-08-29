package com.telepaiement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Un client de la plateforme de telepaiement.
 * Un client peut posseder plusieurs comptes bancaires.
 */
@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant metier / d'affichage du client (le "N client" de l'ecran Consultation). */
    @Column(name = "numero_client", unique = true)
    private String numeroClient;

    /**
     * Numero d'Identification Fiscale : identifie le contribuable.
     * Sert, avec taxPayerIban, a verifier aupres de la DGI qu'il s'agit
     * de la meme personne (decision OK/KO lors de l'ajout d'un compte).
     */
    @Column(nullable = false, unique = true)
    private String nif;

    /** IBAN du contribuable declare a la DGI. */
    @Column(name = "taxpayer_iban", nullable = false)
    private String taxPayerIban;

    @Column(nullable = false)
    private String nom;

    private String prenom;

    private String email;

    private String telephone;

    /** Comptes bancaires rattaches a ce client. */
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CompteBancaire> comptes = new ArrayList<>();
}
