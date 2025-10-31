package com.example.spring_boot.repository;

import com.example.spring_boot.model.CommandeProduit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository pour la gestion des relations CommandeProduit
 */
@Repository
public interface CommandeProduitRepository extends JpaRepository<CommandeProduit, Long> {

    /**
     * Recherche des relations par commande fournisseur
     */
    List<CommandeProduit> findByCommandeFournisseurId(Long commandeFournisseurId);

    /**
     * Recherche des relations par produit
     */
    List<CommandeProduit> findByProduitId(Long produitId);

    /**
     * Recherche d'une relation spécifique commande-produit
     */
    CommandeProduit findByCommandeFournisseurIdAndProduitId(Long commandeFournisseurId, Long produitId);

    /**
     * Calcul du montant total d'une commande
     */
    @Query("SELECT COALESCE(SUM(cp.montantLigne), 0) FROM CommandeProduit cp WHERE cp.commandeFournisseur.id = :commandeFournisseurId")
    BigDecimal calculateMontantTotalCommande(@Param("commandeFournisseurId") Long commandeFournisseurId);

    /**
     * Calcul de la quantité totale commandée pour un produit
     */
    @Query("SELECT COALESCE(SUM(cp.quantite), 0) FROM CommandeProduit cp WHERE cp.produit.id = :produitId")
    Integer calculateQuantiteTotaleCommandeeProduit(@Param("produitId") Long produitId);

    /**
     * Produits les plus commandés
     */
    @Query("SELECT cp.produit.nom, SUM(cp.quantite) as totalQuantite " +
           "FROM CommandeProduit cp " +
           "GROUP BY cp.produit.id, cp.produit.nom " +
           "ORDER BY totalQuantite DESC")
    List<Object[]> findProduitsLesPlusCommandes();

    /**
     * Commandes contenant un produit spécifique
     */
    @Query("SELECT cp FROM CommandeProduit cp WHERE cp.produit.id = :produitId ORDER BY cp.commandeFournisseur.dateCommande DESC")
    List<CommandeProduit> findCommandesContenant(@Param("produitId") Long produitId);

    /**
     * Statistiques des commandes-produits
     */
    @Query("SELECT " +
           "COUNT(cp) as totalLignes, " +
           "COALESCE(SUM(cp.quantite), 0) as quantiteTotale, " +
           "COALESCE(SUM(cp.montantLigne), 0) as montantTotal, " +
           "COUNT(DISTINCT cp.produit.id) as nombreProduitsDistincts " +
           "FROM CommandeProduit cp")
    Object getStatistiques();

    /**
     * Prix moyen d'achat par produit
     */
    @Query("SELECT cp.produit.nom, AVG(cp.prixUnitaire) " +
           "FROM CommandeProduit cp " +
           "GROUP BY cp.produit.id, cp.produit.nom " +
           "ORDER BY cp.produit.nom")
    List<Object[]> findPrixMoyenParProduit();

    /**
     * Suppression des relations par commande
     */
    void deleteByCommandeFournisseurId(Long commandeFournisseurId);

    /**
     * Vérifie si un produit est dans une commande
     */
    boolean existsByCommandeFournisseurIdAndProduitId(Long commandeFournisseurId, Long produitId);
}
