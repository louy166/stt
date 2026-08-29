package com.telepaiement.controller;

import com.telepaiement.dto.DecisionUi;
import com.telepaiement.service.DemandeCompteService;
import com.telepaiement.service.OrdrePaiementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Recoit la decision de l'operateur (depuis le popup) et la transmet a STT.
 */
@RestController
@RequestMapping("/decisions")
@RequiredArgsConstructor
public class DecisionWebController {

    private final DemandeCompteService demandeService;
    private final OrdrePaiementService ordreService;

    @PostMapping("/account")
    public ResponseEntity<Void> account(@RequestBody DecisionUi req) {
        boolean autorise = "AUTHORIZED".equalsIgnoreCase(req.getStatus());
        demandeService.decider(req.getTransactionId(), autorise, req.getRejectionReasonCode());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/payment")
    public ResponseEntity<Void> payment(@RequestBody DecisionUi req) {
        boolean executer = "EXECUTED".equalsIgnoreCase(req.getStatus());
        ordreService.decider(req.getTransactionId(), executer, req.getRejectionReasonCode());
        return ResponseEntity.ok().build();
    }
}
