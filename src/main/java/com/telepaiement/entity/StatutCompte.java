package com.telepaiement.entity;

/**
 * Etat d'un compte bancaire dans le processus d'ajout (voir diagramme "Ajout du compte").
 */
public enum StatutCompte {
    EN_ATTENTE,  // compte cree, en cours de verification (appel DGI)
    VALIDE,      // decision OK : compte utilisable pour les paiements
    REJETE       // decision KO : compte refuse
}
