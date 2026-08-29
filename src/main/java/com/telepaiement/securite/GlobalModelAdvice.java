package com.telepaiement.securite;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private Authentication auth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean aAutorite(String autorite) {
        Authentication a = auth();
        return a != null && a.isAuthenticated()
                && a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals(autorite));
    }

    @ModelAttribute("currentUser")
    public String currentUser() {
        Authentication a = auth();
        return (a != null && a.isAuthenticated() && !"anonymousUser".equals(a.getPrincipal())) ? a.getName() : null;
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() { return aAutorite("ROLE_ADMIN"); }

    @ModelAttribute("canAjout")
    public boolean canAjout() { return aAutorite("ROLE_AJOUT"); }

    @ModelAttribute("canPaiement")
    public boolean canPaiement() { return aAutorite("ROLE_PAIEMENT"); }
}
