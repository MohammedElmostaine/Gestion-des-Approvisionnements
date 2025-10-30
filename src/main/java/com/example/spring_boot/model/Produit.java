package com.example.spring_boot.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entité représentant un produit
 */
@Entity
@Table(name = "produits", indexes = {
    @Index(name = "idx_produit_nom", columnList = "nom"),
    @Index(name = "idx_produit_categorie", columnList = "categorie")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Column(name = "nom", nullable = false, length = 200)
    private String nom;

    @Column(name = "description", length = 1000)
    private String description;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @Column(name = "prix_unitaire", nullable = false, precision = 15, scale = 4)
    private BigDecimal prixUnitaire;

    @Column(name = "categorie", length = 100)
    private String categorie;

    @NotNull(message = "Le stock actuel est obligatoire")
    @Column(name = "stock_actuel", nullable = false)
    @Builder.Default
    private Integer stockActuel = 0;

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @Column(name = "date_creation", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations

    /**
     * Relation ManyToMany avec CommandeFournisseur via entité intermédiaire CommandeProduit
     */
    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<CommandeProduit> commandeProduits = new HashSet<>();

    /**
     * Relation OneToMany avec MouvementStock
     */
    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MouvementStock> mouvements;

    /**
     * Met à jour automatiquement la date de modification lors des mises à jour
     */
    @PreUpdate
    public void preUpdate() {
        this.dateModification = LocalDateTime.now();
    }

    /**
     * Initialise les valeurs par défaut lors de la persistance
     */
    @PrePersist
    public void prePersist() {
        if (this.dateCreation == null) {
            this.dateCreation = LocalDateTime.now();
        }
        if (this.stockActuel == null) {
            this.stockActuel = 0;
        }
    }

    /**
     * Méthode utilitaire pour ajouter du stock
     */
    public void ajouterStock(Integer quantite) {
        if (quantite != null && quantite > 0) {
            this.stockActuel = (this.stockActuel != null ? this.stockActuel : 0) + quantite;
        }
    }

    /**
     * Méthode utilitaire pour retirer du stock
     */
    public void retirerStock(Integer quantite) {
        if (quantite != null && quantite > 0) {
            this.stockActuel = Math.max(0, (this.stockActuel != null ? this.stockActuel : 0) - quantite);
        }
    }

    /**
     * Vérifie si le produit est en rupture de stock
     */
    public boolean isEnRuptureStock() {
        return stockActuel == null || stockActuel <= 0;
    }

    /**
     * Calcule la valeur du stock actuel
     */
    public BigDecimal getValeurStock() {
        if (stockActuel == null || coutUnitaire == null) {
            return BigDecimal.ZERO;
        }
        return coutUnitaire.multiply(BigDecimal.valueOf(stockActuel));
    }
}
