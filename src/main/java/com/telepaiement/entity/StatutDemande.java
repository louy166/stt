package com.telepaiement.entity;

/** Cycle de vie d'une demande d'ajout de compte recue de STT. */
public enum StatutDemande {
    RECUE,     // notification recue de STT
    VALIDEE,   // detail recupere + decision OK envoyee a STT
    REJETEE,   // decision KO envoyee a STT
    ERREUR     // erreur pendant le traitement
}
