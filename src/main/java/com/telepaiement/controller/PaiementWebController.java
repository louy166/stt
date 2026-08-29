package com.telepaiement.controller;

import com.telepaiement.entity.MotifRejet;
import com.telepaiement.service.NotificationVueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Écran "Paiement" : la banque VOIT les notifications PAYMENT envoyées par STT
 * et les DÉCIDE (Exécuter/Rejeter -> envoyé à STT).
 */
@Controller
@RequiredArgsConstructor
public class PaiementWebController {

    private final NotificationVueService notifVueService;

    @GetMapping("/paiements/nouveau")
    public String formulaire(Model model) {
        model.addAttribute("notifications", notifVueService.paiements().stream().filter(com.telepaiement.dto.NotificationVue::isPending).toList());
        model.addAttribute("motifs", MotifRejet.values());
        return "paiement-form";
    }
}
