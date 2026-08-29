package com.telepaiement.service;

import com.telepaiement.entity.*;
import com.telepaiement.repository.FichierPaiementRepository;
import com.telepaiement.repository.OrdrePaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Genere un fichier regroupant les paiements EXECUTED pas encore inclus dans un fichier.
 */
@Service
@RequiredArgsConstructor
public class FichierService {

    private final OrdrePaiementRepository ordreRepo;
    private final FichierPaiementRepository fichierRepo;

    @Transactional
    public FichierPaiement genererFichier() {
        List<OrdrePaiement> aTraiter =
                ordreRepo.findByStatutAndGenereDansFichierFalse(StatutPaiement.EXECUTED);
        if (aTraiter.isEmpty()) return null;

        String nom = "PAIEMENTS_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";

        FichierPaiement fichier = fichierRepo.save(FichierPaiement.builder()
                .nom(nom)
                .nombreTransactions(aTraiter.size())
                .build());

        for (OrdrePaiement o : aTraiter) {
            o.setGenereDansFichier(true);
            o.setFichier(fichier);
        }
        ordreRepo.saveAll(aTraiter);
        return fichier;
    }

    public List<FichierPaiement> tousLesFichiers() {
        return fichierRepo.findAll();
    }

    public FichierPaiement parId(Long id) {
        return fichierRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fichier introuvable"));
    }

    @Transactional(readOnly = true)
    public String csvParId(Long id) {
        FichierPaiement f = parId(id);
        StringBuilder sb = new StringBuilder("transactionId;nif;iban;montant;transactionIdBank;date\n");
        for (OrdrePaiement o : f.getOrdres()) {
            sb.append(o.getTransactionId()).append(";")
              .append(o.getNif() != null ? o.getNif() : "").append(";")
              .append(o.getTaxPayerIban() != null ? o.getTaxPayerIban() : "").append(";")
              .append(o.getAmount() != null ? o.getAmount() : "").append(";")
              .append(o.getTransactionIdBank() != null ? o.getTransactionIdBank() : "").append(";")
              .append(o.getOperationDate() != null ? o.getOperationDate() : "").append("\n");
        }
        return sb.toString();
    }
}
