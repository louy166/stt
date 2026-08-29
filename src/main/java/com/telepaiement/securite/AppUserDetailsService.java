package com.telepaiement.securite;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur u = repo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + username));

        List<SimpleGrantedAuthority> autorites = new ArrayList<>();
        switch (u.getRole()) {
            // L'admin gère seulement les utilisateurs (site admin séparé)
            case ADMIN -> autorites.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            case AJOUT -> autorites.add(new SimpleGrantedAuthority("ROLE_AJOUT"));
            case PAIEMENT -> autorites.add(new SimpleGrantedAuthority("ROLE_PAIEMENT"));
            case TOUS -> {
                autorites.add(new SimpleGrantedAuthority("ROLE_AJOUT"));
                autorites.add(new SimpleGrantedAuthority("ROLE_PAIEMENT"));
            }
        }
        return new User(u.getUsername(), u.getPassword(), autorites);
    }
}
