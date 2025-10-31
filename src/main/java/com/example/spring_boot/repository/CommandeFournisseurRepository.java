package com.example.spring_boot.repository;

import com.example.spring_boot.model.CommandeFournisseur;
import com.example.spring_boot.model.enums.StatutCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeFournisseurRepository extends JpaRepository<CommandeFournisseur, Long> {
    Page<CommandeFournisseur> findByStatut(StatutCommande statut, Pageable pageable);
}
