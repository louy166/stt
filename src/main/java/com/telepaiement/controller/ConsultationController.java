package com.telepaiement.controller;

import com.telepaiement.service.CompteService;
import com.telepaiement.service.DemandeCompteService;
import com.telepaiement.service.OrdrePaiementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Consultation filtrée par rôle :
 *  - un opérateur AJOUT ne voit que les ajouts de compte,
 *  - un opérateur PAIEMENT ne voit que les paiements,
 *  - un opérateur TOUS voit les deux.
 */
@Controller
@RequiredArgsConstructor
public class ConsultationController {

    private final DemandeCompteService demandeService;
    private final OrdrePaiementService ordreService;
    private final CompteService compteService;

    @GetMapping("/consultation")
    public String consultation(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean canAjout = aAutorite(auth, "ROLE_AJOUT");
        boolean canPaiement = aAutorite(auth, "ROLE_PAIEMENT");

        if (canAjout) {
            model.addAttribute("demandes", demandeService.toutesLesDemandes());
            model.addAttribute("comptes", compteService.comptesValides());
        }
        if (canPaiement) {
            model.addAttribute("ordres", ordreService.tousLesOrdres());
        }
        return "consultation";
    }

    private boolean aAutorite(Authentication auth, String autorite) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(autorite));
    }
}
