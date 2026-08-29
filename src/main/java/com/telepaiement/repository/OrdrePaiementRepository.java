package com.telepaiement.repository;

import com.telepaiement.entity.OrdrePaiement;
import com.telepaiement.entity.StatutPaiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdrePaiementRepository extends JpaRepository<OrdrePaiement, Long> {
    Optional<OrdrePaiement> findByTransactionId(String transactionId);
    List<OrdrePaiement> findByStatutAndGenereDansFichierFalse(StatutPaiement statut);
}
