package com.telepaiement.securite;

/** Groupes d'utilisateurs du site de télépaiement. */
public enum RoleUtilisateur {
    ADMIN("Administrateur"),
    AJOUT("Ajout de compte"),
    PAIEMENT("Paiement"),
    TOUS("Les deux (ajout + paiement)");

    private final String libelle;
    RoleUtilisateur(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
