package com.example.spring_boot.repository;

import com.example.spring_boot.model.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des produits
 */
@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Optional<Produit> findByNom(String nom);
    Page<Produit> findByNomContainingIgnoreCase(String keyword, Pageable pageable);

    /**
     * Recherche des produits par catégorie
     */
    List<Produit> findByCategorie(String categorie);

    /**
     * Recherche des produits par catégorie (insensible à la casse)
     */
    List<Produit> findByCategorieIgnoreCase(String categorie);

    /**
     * Recherche des produits avec stock actuel inférieur ou égal à une valeur
     */
    List<Produit> findByStockActuelLessThanEqual(Integer seuil);

    /**
     * Recherche des produits en rupture de stock
     */
    @Query("SELECT p FROM Produit p WHERE p.stockActuel <= 0")
    List<Produit> findProduitsEnRupture();

    /**
     * Recherche des produits avec stock faible (paramétrable)
     */
    @Query("SELECT p FROM Produit p WHERE p.stockActuel <= :seuil AND p.stockActuel > 0")
    List<Produit> findProduitsStockFaible(@Param("seuil") Integer seuil);

    /**
     * Recherche paginée avec filtres multiples
     */
    @Query("SELECT p FROM Produit p WHERE " +
           "(:nom IS NULL OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
           "(:categorie IS NULL OR LOWER(p.categorie) LIKE LOWER(CONCAT('%', :categorie, '%'))) AND " +
           "(:prixMin IS NULL OR p.prixUnitaire >= :prixMin) AND " +
           "(:prixMax IS NULL OR p.prixUnitaire <= :prixMax) AND " +
           "(:stockMin IS NULL OR p.stockActuel >= :stockMin)")
    Page<Produit> findWithFilters(
            @Param("nom") String nom,
            @Param("categorie") String categorie,
            @Param("prixMin") BigDecimal prixMin,
            @Param("prixMax") BigDecimal prixMax,
            @Param("stockMin") Integer stockMin,
            Pageable pageable
    );

    /**
     * Recherche globale dans les produits
     */
    @Query("SELECT p FROM Produit p WHERE " +
           "LOWER(p.nom) LIKE LOWER(CONCAT('%', :critere, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :critere, '%')) OR " +
           "LOWER(p.categorie) LIKE LOWER(CONCAT('%', :critere, '%'))")
    Page<Produit> findByGlobalSearch(@Param("critere") String critere, Pageable pageable);

    /**
     * Calcul de la valeur totale du stock
     */
    @Query("SELECT COALESCE(SUM(p.stockActuel * p.coutUnitaire), 0) FROM Produit p WHERE p.coutUnitaire IS NOT NULL")
    BigDecimal calculateTotalStockValue();

    /**
     * Calcul de la valeur du stock par catégorie
     */
    @Query("SELECT p.categorie, COALESCE(SUM(p.stockActuel * p.coutUnitaire), 0) " +
           "FROM Produit p WHERE p.coutUnitaire IS NOT NULL " +
           "GROUP BY p.categorie")
    List<Object[]> calculateStockValueByCategory();

    /**
     * Statistiques du stock
     */
    @Query("SELECT " +
           "COUNT(p) as totalProduits, " +
           "COUNT(CASE WHEN p.stockActuel = 0 THEN 1 END) as produitsEnRupture, " +
           "COUNT(CASE WHEN p.stockActuel <= :seuil AND p.stockActuel > 0 THEN 1 END) as produitsStockFaible, " +
           "COALESCE(SUM(p.stockActuel), 0) as quantiteTotale " +
           "FROM Produit p")
    Object getStockStatistics(@Param("seuil") Integer seuil);

    /**
     * Produits les plus commandés (via CommandeProduit)
     */
    @Query("SELECT p, SUM(cp.quantite) as totalCommande " +
           "FROM Produit p " +
           "JOIN p.commandeProduits cp " +
           "GROUP BY p " +
           "ORDER BY totalCommande DESC")
    List<Object[]> findProduitsLesPlusCommandes(Pageable pageable);

    /**
     * Recherche des produits par plage de prix
     */
    List<Produit> findByPrixUnitaireBetween(BigDecimal prixMin, BigDecimal prixMax);

    /**
     * Compte le nombre total de produits
     */
    long count();

    /**
     * Vérifie l'existence d'un produit par nom exact
     */
    boolean existsByNomIgnoreCase(String nom);
}
