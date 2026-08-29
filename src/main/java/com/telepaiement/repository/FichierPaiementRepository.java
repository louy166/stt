package com.telepaiement.repository;

import com.telepaiement.entity.FichierPaiement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FichierPaiementRepository extends JpaRepository<FichierPaiement, Long> {
}
