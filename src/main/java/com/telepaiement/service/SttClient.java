package com.telepaiement.service;

import com.telepaiement.config.SttProperties;
import com.telepaiement.dto.DecisionRequest;
import com.telepaiement.dto.DetailCompteResponse;
import com.telepaiement.dto.DetailPaiementResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Client de l'API STT (systeme des impots), consommee par la banque :
 *  - recupererDetailCompte   : GET  {base}/notification/ACCOUNT/{transactionId}
 *  - recupererDetailPaiement : GET  {base}/notification/PAYMENT/{transactionId}
 *  - envoyerDecision         : POST {base}/update
 *
 * Chaque appel reel porte l'en-tete "Authorization: Bearer <token>"
 * (token fourni par SttTokenService, OAuth2 client_credentials).
 * En mode mock (stt.mock=true), aucun appel HTTP ni token.
 */
@Service
@Slf4j
public class SttClient {

    private final SttProperties props;
    private final SttTokenService tokenService;
    private final RestClient rest = RestClient.create();

    private final Map<String, DetailCompteResponse> comptesSimules = new HashMap<>();
    private final Map<String, DetailPaiementResponse> paiementsSimules = new HashMap<>();

    public SttClient(SttProperties props, SttTokenService tokenService) {
        this.props = props;
        this.tokenService = tokenService;

        comptesSimules.put("TX-OK", compte("TX-OK",
                "MR13000010010001234567890134", "ADIAS SA", "01234567", "22171190"));
        comptesSimules.put("TX-KO", compte("TX-KO",
                "MR00000000000000000000000000", "SOCIETE INCONNUE", "99999999", "22000000"));

        paiementsSimules.put("PAY-OK", paiement("PAY-OK",
                "MR13000010010001234567890134", "ADIAS SA", "56402324", "1*******29", "22171190",
                new BigDecimal("30000.0")));
        paiementsSimules.put("PAY-KO", paiement("PAY-KO",
                "MR00000000000000000000000000", "SOCIETE INCONNUE", "99999999", "0*******00", "22000000",
                new BigDecimal("15000.0")));
    }

    /** GET /notification/ACCOUNT/{transactionId} */
    public DetailCompteResponse recupererDetailCompte(String transactionId) {
        if (props.isMock()) {
            DetailCompteResponse d = comptesSimules.getOrDefault(transactionId,
                    compte(transactionId, "MR00000000000000000000000000", "INCONNU", "00000000", "00000000"));
            log.info("[STT mock] GET /notification/ACCOUNT/{} -> iban={}", transactionId, d.getTaxPayerIban());
            return d;
        }
        return rest.get()
                .uri(props.getBaseUrl() + "/notification/ACCOUNT/{id}", transactionId)
                .header("Authorization", "Bearer " + tokenService.getToken())
                .retrieve()
                .body(DetailCompteResponse.class);
    }

    /** GET /notification/PAYMENT/{transactionId} */
    public DetailPaiementResponse recupererDetailPaiement(String transactionId) {
        if (props.isMock()) {
            DetailPaiementResponse d = paiementsSimules.getOrDefault(transactionId,
                    paiement(transactionId, "MR00000000000000000000000000", "INCONNU", "00000000",
                            "0*******00", "00000000", new BigDecimal("0.0")));
            log.info("[STT mock] GET /notification/PAYMENT/{} -> iban={} amount={}",
                    transactionId, d.getTaxPayerIban(), d.getAmount());
            return d;
        }
        return rest.get()
                .uri(props.getBaseUrl() + "/notification/PAYMENT/{id}", transactionId)
                .header("Authorization", "Bearer " + tokenService.getToken())
                .retrieve()
                .body(DetailPaiementResponse.class);
    }

    /** POST /update */
    public void envoyerDecision(DecisionRequest decision) {
        if (props.isMock()) {
            log.info("[STT mock] POST /update -> {}", decision);
            return;
        }
        rest.post()
                .uri(props.getBaseUrl() + "/update")
                .header("Authorization", "Bearer " + tokenService.getToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(decision)
                .retrieve()
                .toBodilessEntity();
    }

    private DetailCompteResponse compte(String txId, String iban, String legalName, String nif, String phone) {
        DetailCompteResponse d = new DetailCompteResponse();
        d.setTransactionId(txId);
        d.setOperationType("ACCOUNT");
        d.setTaxPayerIban(iban);
        d.setTaxPayerLegalName(legalName);
        d.setNif(nif);
        d.setTaxPayerPhoneNumber(phone);
        d.setOperationDate("2022-12-13T19:20:45.274");
        return d;
    }

    private DetailPaiementResponse paiement(String txId, String iban, String legalName, String nif,
                                            String ntd, String phone, BigDecimal amount) {
        DetailPaiementResponse d = new DetailPaiementResponse();
        d.setTransactionId(txId);
        d.setOperationType("PAYMENT");
        d.setTaxPayerIban(iban);
        d.setTaxPayerLegalName(legalName);
        d.setNif(nif);
        d.setNtd(ntd);
        d.setTaxPayerPhoneNumber(phone);
        d.setAmount(amount);
        d.setOperationDate("2022-12-13T19:20:45.274");
        return d;
    }
}
