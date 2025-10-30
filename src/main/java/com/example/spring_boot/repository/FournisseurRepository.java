package com.example.spring_boot.repository;

import com.example.spring_boot.model.Fournisseur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des fournisseurs
 */
@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {

    /**
     * Recherche un fournisseur par son ICE
     */
    Optional<Fournisseur> findByIce(String ice);

    Optional<Fournisseur> findByEmail(String email);
    Page<Fournisseur> findBySocieteContainingIgnoreCase(String keyword, Pageable pageable);


    /**
     * Recherche des fournisseurs actifs
     */
    List<Fournisseur> findByActifTrue();

    /**
     * Recherche des fournisseurs par ville
     */
    List<Fournisseur> findByVilleIgnoreCase(String ville);

    /**
     * Recherche des fournisseurs par pays
     */
    List<Fournisseur> findByPaysIgnoreCase(String pays);

    /**
     * Recherche paginée avec filtres
     */
    @Query("SELECT f FROM Fournisseur f WHERE " +
           "(:societe IS NULL OR LOWER(f.societe) LIKE LOWER(CONCAT('%', :societe, '%'))) AND " +
           "(:ville IS NULL OR LOWER(f.ville) LIKE LOWER(CONCAT('%', :ville, '%'))) AND " +
           "(:pays IS NULL OR LOWER(f.pays) LIKE LOWER(CONCAT('%', :pays, '%'))) AND " +
           "(:actif IS NULL OR f.actif = :actif)")
    Page<Fournisseur> findWithFilters(
            @Param("societe") String societe,
            @Param("ville") String ville,
            @Param("pays") String pays,
            @Param("actif") Boolean actif,
            Pageable pageable
    );

    /**
     * Compte le nombre de fournisseurs actifs
     */
    long countByActifTrue();

    /**
     * Vérifie si un ICE existe déjà (pour validation d'unicité)
     */
    boolean existsByIce(String ice);

    /**
     * Vérifie si un email existe déjà (pour validation d'unicité)
     */
    boolean existsByEmail(String email);

    /**
     * Recherche des fournisseurs avec des commandes en cours
     */
    @Query("SELECT DISTINCT f FROM Fournisseur f JOIN f.commandes c WHERE c.statut IN ('EN_ATTENTE', 'VALIDEE')")
    List<Fournisseur> findFournisseursAvecCommandesEnCours();

    /**
     * Recherche par critères multiples (recherche globale)
     */
    @Query("SELECT f FROM Fournisseur f WHERE " +
           "LOWER(f.societe) LIKE LOWER(CONCAT('%', :critere, '%')) OR " +
           "LOWER(f.contact) LIKE LOWER(CONCAT('%', :critere, '%')) OR " +
           "LOWER(f.email) LIKE LOWER(CONCAT('%', :critere, '%')) OR " +
           "LOWER(f.ville) LIKE LOWER(CONCAT('%', :critere, '%')) OR " +
           "f.ice LIKE CONCAT('%', :critere, '%')")
    Page<Fournisseur> findByGlobalSearch(@Param("critere") String critere, Pageable pageable);
}
