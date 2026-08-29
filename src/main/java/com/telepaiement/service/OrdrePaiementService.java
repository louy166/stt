package com.telepaiement.service;

import com.telepaiement.dto.DecisionRequest;
import com.telepaiement.dto.DetailPaiementResponse;
import com.telepaiement.entity.OrdrePaiement;
import com.telepaiement.entity.StatutPaiement;
import com.telepaiement.repository.OrdrePaiementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Execution d'un ordre de paiement (cote banque / IF).
 *  - traiterNotification : recoit la notification, recupere le detail, envoie l'initiation
 *    (IN_PROGRESS = prise en charge) a STT. Statut IN_PROGRESS = EN ATTENTE de decision finale.
 *  - decider : decision finale de l'operateur (EXECUTED ou REJECTED) envoyee a STT (POST /update).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrdrePaiementService {

    private final SttClient sttClient;
    private final OrdrePaiementRepository ordreRepo;

    @Transactional
    public OrdrePaiement traiterNotification(String transactionId) {
        OrdrePaiement existant = ordreRepo.findByTransactionId(transactionId).orElse(null);
        if (existant != null) return existant;

        OrdrePaiement ordre = OrdrePaiement.builder()
                .transactionId(transactionId)
                .operationType("PAYMENT")
                .statut(StatutPaiement.NOTIFIE)
                .build();

        try {
            DetailPaiementResponse d = sttClient.recupererDetailPaiement(transactionId);
            ordre.setTaxPayerIban(d.getTaxPayerIban());
            ordre.setTaxPayerLegalName(d.getTaxPayerLegalName());
            ordre.setNif(d.getNif());
            ordre.setNtd(d.getNtd());
            ordre.setTaxPayerPhoneNumber(d.getTaxPayerPhoneNumber());
            ordre.setAmount(d.getAmount());
            ordre.setOperationDate(parseDate(d.getOperationDate()));

            // Initiation (prise en charge) automatique -> EN ATTENTE de decision finale
            ordre.setStatut(StatutPaiement.IN_PROGRESS);
            sttClient.envoyerDecision(DecisionRequest.paiementInitiation(transactionId));
        } catch (Exception e) {
            log.error("Erreur de traitement de la notification PAYMENT {}", transactionId, e);
            ordre.setStatut(StatutPaiement.REJECTED);
            ordre.setRejectionReasonCode("802");
        }

        return ordreRepo.save(ordre);
    }

    /** Decision finale manuelle de l'operateur (EXECUTED ou REJECTED). */
    @Transactional
    public OrdrePaiement decider(String transactionId, boolean executer, String motif) {
        OrdrePaiement o = ordreRepo.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Ordre introuvable : " + transactionId));

        if (executer) {
            String transactionIdBank = "BK-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
            o.setStatut(StatutPaiement.EXECUTED);
            o.setTransactionIdBank(transactionIdBank);
            o.setRejectionReasonCode(null);
            sttClient.envoyerDecision(DecisionRequest.paiementExecute(transactionId, transactionIdBank));
        } else {
            o.setStatut(StatutPaiement.REJECTED);
            o.setRejectionReasonCode(motif);
            sttClient.envoyerDecision(DecisionRequest.paiementRejete(transactionId, motif));
        }
        return ordreRepo.save(o);
    }

    private LocalDateTime parseDate(String s) {
        try { return s != null ? LocalDateTime.parse(s) : null; }
        catch (Exception e) { return null; }
    }

    public List<OrdrePaiement> tousLesOrdres() {
        return ordreRepo.findAll();
    }
}
