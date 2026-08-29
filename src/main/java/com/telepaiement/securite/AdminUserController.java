package com.telepaiement.securite;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Interface d'administration : l'ADMIN crée les utilisateurs du site et leur attribue un rôle.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/utilisateurs")
public class AdminUserController {

    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("utilisateurs", repo.findAll());
        model.addAttribute("roles", RoleUtilisateur.values());
        return "admin-utilisateurs";
    }

    @PostMapping
    public String ajouter(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String nomComplet,
                          @RequestParam RoleUtilisateur role,
                          RedirectAttributes ra) {
        if (repo.findByUsername(username).isPresent()) {
            ra.addFlashAttribute("erreur", "L'identifiant « " + username + " » existe déjà.");
        } else {
            repo.save(Utilisateur.builder()
                    .username(username)
                    .password(encoder.encode(password))
                    .nomComplet(nomComplet)
                    .role(role)
                    .build());
            ra.addFlashAttribute("succes", "Utilisateur « " + username + " » créé.");
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        repo.findById(id).ifPresent(u -> {
            if ("admin".equals(u.getUsername())) {
                ra.addFlashAttribute("erreur", "Impossible de supprimer l'admin principal.");
            } else {
                repo.deleteById(id);
                ra.addFlashAttribute("succes", "Utilisateur « " + u.getUsername() + " » supprimé.");
            }
        });
        return "redirect:/admin/utilisateurs";
    }
}
