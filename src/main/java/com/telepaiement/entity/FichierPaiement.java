package com.telepaiement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Fichier regroupant plusieurs ordres de paiement (ecran "Generer le fichier").
 * Correspond a l'etape "Generation de fichier" du diagramme d'execution.
 */
@Entity
@Table(name = "fichiers_paiement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FichierPaiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "date_generation")
    private LocalDateTime dateGeneration;

    @Column(name = "nombre_transactions")
    private Integer nombreTransactions;

    @OneToMany(mappedBy = "fichier")
    @Builder.Default
    private List<OrdrePaiement> ordres = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.dateGeneration = LocalDateTime.now();
    }
}
