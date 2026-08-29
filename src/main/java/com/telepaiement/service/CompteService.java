package com.telepaiement.service;

import com.telepaiement.entity.CompteBancaire;
import com.telepaiement.entity.StatutCompte;
import com.telepaiement.repository.CompteBancaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lecture des comptes bancaires cote banque.
 * Les comptes sont crees automatiquement quand une demande STT est acceptee (OK)
 * par DemandeCompteService.
 */
@Service
@RequiredArgsConstructor
public class CompteService {

    private final CompteBancaireRepository compteRepo;

    public List<CompteBancaire> tousLesComptes() {
        return compteRepo.findAll();
    }

    public List<CompteBancaire> comptesValides() {
        return compteRepo.findByStatut(StatutCompte.VALIDE);
    }
}
