package com.telepaiement.repository;

import com.telepaiement.entity.CompteBancaire;
import com.telepaiement.entity.StatutCompte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompteBancaireRepository extends JpaRepository<CompteBancaire, Long> {
    List<CompteBancaire> findByStatut(StatutCompte statut);
    List<CompteBancaire> findByClientId(Long clientId);
}
