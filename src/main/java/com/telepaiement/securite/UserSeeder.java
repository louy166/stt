package com.telepaiement.securite;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crée des utilisateurs de démonstration au démarrage (mots de passe hachés BCrypt).
 */
@Component
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {

    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        creer("admin", "admin123", "Administrateur", RoleUtilisateur.ADMIN);
        creer("agent_compte", "compte123", "Agent Ajout de compte", RoleUtilisateur.AJOUT);
        creer("agent_paiement", "paiement123", "Agent Paiement", RoleUtilisateur.PAIEMENT);
    }

    private void creer(String username, String motDePasse, String nom, RoleUtilisateur role) {
        if (repo.findByUsername(username).isEmpty()) {
            repo.save(Utilisateur.builder()
                    .username(username)
                    .password(encoder.encode(motDePasse))
                    .nomComplet(nom)
                    .role(role)
                    .build());
        }
    }
}
