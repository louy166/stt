package com.telepaiement.service;

import com.telepaiement.dto.DecisionRequest;
import com.telepaiement.dto.DetailCompteResponse;
import com.telepaiement.entity.*;
import com.telepaiement.repository.ClientRepository;
import com.telepaiement.repository.CompteBancaireRepository;
import com.telepaiement.repository.DemandeCompteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Ajout de compte (cote banque / IF).
 *  - traiterNotification : recoit la notification et recupere le detail (statut RECUE = EN ATTENTE).
 *    AUCUNE decision automatique : c'est l'operateur qui decide ensuite.
 *  - decider : envoie la decision (AUTHORIZED/REJECTED) a STT (POST /update) et cree le compte si autorise.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DemandeCompteService {

    private final SttClient sttClient;
    private final DemandeCompteRepository demandeRepo;
    private final ClientRepository clientRepo;
    private final CompteBancaireRepository compteRepo;

    @Transactional
    public DemandeCompte traiterNotification(String notificationType, String transactionId) {
        DemandeCompte existante = demandeRepo.findByTransactionId(transactionId).orElse(null);
        if (existante != null) return existante;

        DemandeCompte demande = DemandeCompte.builder()
                .transactionId(transactionId)
                .operationType(notificationType)
                .statut(StatutDemande.RECUE)   // EN ATTENTE de decision
                .build();

        try {
            DetailCompteResponse detail = sttClient.recupererDetailCompte(transactionId);
            demande.setTaxPayerIban(detail.getTaxPayerIban());
            demande.setTaxPayerLegalName(detail.getTaxPayerLegalName());
            demande.setNif(detail.getNif());
            demande.setTaxPayerPhoneNumber(detail.getTaxPayerPhoneNumber());
            demande.setOperationDate(parseDate(detail.getOperationDate()));
        } catch (Exception e) {
            log.error("Erreur de recuperation du detail ACCOUNT {}", transactionId, e);
            demande.setStatut(StatutDemande.ERREUR);
        }

        return demandeRepo.save(demande);
    }

    /** Decision manuelle de l'operateur (AUTHORIZED ou REJECTED). */
    @Transactional
    public DemandeCompte decider(String transactionId, boolean autorise, String motif) {
        DemandeCompte d = demandeRepo.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable : " + transactionId));

        if (autorise) {
            d.setDecision("AUTHORIZED");
            d.setStatut(StatutDemande.VALIDEE);
            d.setRejectionReasonCode(null);
            sttClient.envoyerDecision(DecisionRequest.compte(transactionId, true, null));
            creerCompte(d);
        } else {
            d.setDecision("REJECTED");
            d.setStatut(StatutDemande.REJETEE);
            d.setRejectionReasonCode(motif);
            sttClient.envoyerDecision(DecisionRequest.compte(transactionId, false, motif));
        }
        return demandeRepo.save(d);
    }

    private void creerCompte(DemandeCompte d) {
        Client client = clientRepo.findByNif(d.getNif()).orElseGet(() ->
                clientRepo.save(Client.builder()
                        .nif(d.getNif())
                        .taxPayerIban(d.getTaxPayerIban())
                        .nom(d.getTaxPayerLegalName())
                        .telephone(d.getTaxPayerPhoneNumber())
                        .build()));

        boolean existeDeja = compteRepo.findByClientId(client.getId()).stream()
                .anyMatch(c -> d.getTaxPayerIban() != null && d.getTaxPayerIban().equals(c.getRib()));
        if (!existeDeja) {
            compteRepo.save(CompteBancaire.builder()
                    .rib(d.getTaxPayerIban())
                    .banque("Notre banque")
                    .titulaire(d.getTaxPayerLegalName())
                    .statut(StatutCompte.VALIDE)
                    .client(client)
                    .build());
        }
    }

    private LocalDateTime parseDate(String s) {
        try { return s != null ? LocalDateTime.parse(s) : null; }
        catch (Exception e) { return null; }
    }

    public List<DemandeCompte> toutesLesDemandes() {
        return demandeRepo.findAll();
    }
}
