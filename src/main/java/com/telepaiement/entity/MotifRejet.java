package com.telepaiement.entity;

/** Liste des motifs de rejet (Annexe 2 de la spec). */
public enum MotifRejet {
    COMPTE_INEXISTANT("001", "Numéro de compte inexistant ou invalide"),
    COMPTE_CLOTURE("002", "Compte clôturé"),
    OPPOSITION("003", "Opposition sur le compte"),
    PROVISION_INSUFFISANTE("005", "Provision insuffisante"),
    DECISION_JUDICIAIRE("006", "Décision judiciaire (saisie arrêt, blocage ou faillite)"),
    TITULAIRE_DECEDE("007", "Titulaire décédé"),
    DOUBLON("008", "Doublon"),
    NON_PRISE_EN_CHARGE("009", "Non prise en charge"),
    PAS_DE_REPONSE("800", "Pas de réponse"),
    REJET_DEMANDE("801", "Rejet de la demande"),
    INCIDENT_TECHNIQUE("802", "Incident technique"),
    DEPASSEMENT_PLAFOND("803", "Dépassement de plafond");

    private final String code;
    private final String libelle;

    MotifRejet(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public String getCode() { return code; }
    public String getLibelle() { return libelle; }

    /** Libellé associé a un code (ou le code lui-meme si inconnu). */
    public static String libelle(String code) {
        if (code == null) return null;
        for (MotifRejet m : values()) {
            if (m.code.equals(code)) return m.libelle;
        }
        return code;
    }
}
