package com.telepaiement.repository;

import com.telepaiement.entity.DemandeCompte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DemandeCompteRepository extends JpaRepository<DemandeCompte, Long> {
    Optional<DemandeCompte> findByTransactionId(String transactionId);
}
