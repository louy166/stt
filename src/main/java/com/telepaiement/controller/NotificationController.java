package com.telepaiement.controller;

import com.telepaiement.dto.NotificationRequest;
import com.telepaiement.entity.DemandeCompte;
import com.telepaiement.entity.OrdrePaiement;
import com.telepaiement.service.DemandeCompteService;
import com.telepaiement.service.OrdrePaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoint EXPOSE par la banque (IF), appele par STT.
 * STT notifie une operation : { notificationType, transactionId }.
 *  - notificationType = ACCOUNT -> flux d'ajout de compte
 *  - notificationType = PAYMENT -> flux d'execution de paiement
 *
 * (Sera protege par un Bearer token cote entrant a une etape ulterieure.)
 */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final DemandeCompteService demandeService;
    private final OrdrePaiementService ordreService;

    @PostMapping
    public ResponseEntity<Map<String, String>> recevoir(@Valid @RequestBody NotificationRequest req) {
        String type = req.getNotificationType();
        String transactionId = req.getTransactionId();

        if ("PAYMENT".equalsIgnoreCase(type)) {
            OrdrePaiement o = ordreService.traiterNotification(transactionId);
            return ResponseEntity.accepted().body(Map.of(
                    "transactionId", o.getTransactionId(),
                    "notificationType", "OperationUpdate",
                    "statut", o.getStatut().name()));
        }

        // ACCOUNT (par defaut)
        DemandeCompte d = demandeService.traiterNotification(type, transactionId);
        return ResponseEntity.accepted().body(Map.of(
                "transactionId", d.getTransactionId(),
                "notificationType", "OperationUpdate",
                "statut", d.getStatut().name()));
    }
}
