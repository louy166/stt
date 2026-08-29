package com.telepaiement.service;

import com.telepaiement.dto.NotificationVue;
import com.telepaiement.entity.DemandeCompte;
import com.telepaiement.entity.OrdrePaiement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationVueService {

    private final DemandeCompteService demandeService;
    private final OrdrePaiementService ordreService;

    public List<NotificationVue> toutes() {
        List<NotificationVue> list = new ArrayList<>();

        for (DemandeCompte d : demandeService.toutesLesDemandes()) {
            String statut = d.getStatut() != null ? d.getStatut().name() : null;
            boolean pending = "RECUE".equals(statut);
            list.add(new NotificationVue(
                    d.getTransactionId(), "ACCOUNT", d.getDateReception(), statut, pending,
                    d.getDecision(), d.getRejectionReasonCode(), d.getMotifLibelle(),
                    d.getTaxPayerIban(), d.getTaxPayerLegalName(), d.getNif(),
                    d.getTaxPayerPhoneNumber(), null, null, null));
        }

        for (OrdrePaiement o : ordreService.tousLesOrdres()) {
            String statut = o.getStatut() != null ? o.getStatut().name() : null;
            boolean pending = "NOTIFIE".equals(statut) || "IN_PROGRESS".equals(statut);
            list.add(new NotificationVue(
                    o.getTransactionId(), "PAYMENT", o.getDateReception(), statut, pending,
                    null, o.getRejectionReasonCode(), o.getMotifLibelle(),
                    o.getTaxPayerIban(), o.getTaxPayerLegalName(), o.getNif(),
                    o.getTaxPayerPhoneNumber(), o.getNtd(), o.getMontantFormate(),
                    o.getTransactionIdBank()));
        }

        list.sort((a, b) -> {
            if (a.getDate() == null && b.getDate() == null) return 0;
            if (a.getDate() == null) return 1;
            if (b.getDate() == null) return -1;
            return b.getDate().compareTo(a.getDate());
        });
        return list;
    }

    /** Notifications d'ajout de compte uniquement. */
    public List<NotificationVue> comptes() {
        return toutes().stream().filter(n -> "ACCOUNT".equals(n.getType())).toList();
    }

    /** Notifications de paiement uniquement. */
    public List<NotificationVue> paiements() {
        return toutes().stream().filter(n -> "PAYMENT".equals(n.getType())).toList();
    }
}
