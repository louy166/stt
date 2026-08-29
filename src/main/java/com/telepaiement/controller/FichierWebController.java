package com.telepaiement.controller;

import com.telepaiement.entity.FichierPaiement;
import com.telepaiement.service.FichierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
@RequestMapping("/fichiers")
public class FichierWebController {

    private final FichierService fichierService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("fichiers", fichierService.tousLesFichiers());
        return "fichiers";
    }

    @PostMapping("/generer")
    public String generer(RedirectAttributes ra) {
        FichierPaiement f = fichierService.genererFichier();
        if (f == null) {
            ra.addFlashAttribute("resultatOk", false);
            ra.addFlashAttribute("message", "Aucune transaction a generer.");
        } else {
            ra.addFlashAttribute("resultatOk", true);
            ra.addFlashAttribute("message",
                    "Fichier " + f.getNom() + " genere (" + f.getNombreTransactions() + " transaction(s)).");
        }
        return "redirect:/fichiers";
    }

    @GetMapping("/{id}/telecharger")
    public ResponseEntity<byte[]> telecharger(@PathVariable Long id) {
        FichierPaiement f = fichierService.parId(id);
        byte[] contenu = fichierService.csvParId(id).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + f.getNom() + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(contenu);
    }
}
