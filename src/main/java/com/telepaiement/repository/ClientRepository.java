package com.telepaiement.repository;

import com.telepaiement.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByNumeroClient(String numeroClient);
    Optional<Client> findByNif(String nif);
}
