package com.telepaiement.controller;

import com.telepaiement.entity.MotifRejet;
import com.telepaiement.service.NotificationVueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Écran "Ajouter un compte" : la banque VOIT les notifications ACCOUNT envoyées par STT
 * et les DÉCIDE (Autoriser/Rejeter -> envoyé à STT). L'envoi des notifications est le rôle
 * de STT (écran Simulateur STT), pas de cet écran.
 */
@Controller
@RequiredArgsConstructor
public class CompteWebController {

    private final NotificationVueService notifVueService;

    @GetMapping("/comptes/nouveau")
    public String formulaire(Model model) {
        model.addAttribute("notifications", notifVueService.comptes().stream().filter(com.telepaiement.dto.NotificationVue::isPending).toList());
        model.addAttribute("motifs", MotifRejet.values());
        return "compte-form";
    }
}
