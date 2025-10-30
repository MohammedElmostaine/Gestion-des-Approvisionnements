package com.example.spring_boot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité intermédiaire pour la relation ManyToMany entre CommandeFournisseur et Produit
 * Cette entité permet de stocker la quantité commandée pour chaque produit
 */
@Entity
@Table(name = "commande_produit", indexes = {
    @Index(name = "idx_commande_produit_commande", columnList = "commande_fournisseur_id"),
    @Index(name = "idx_commande_produit_produit", columnList = "produit_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeProduit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Quantité commandée pour ce produit
     */
    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être positive")
    @Column(name = "quantite", nullable = false)
    private Integer quantite;

    /**
     * Prix unitaire au moment de la commande (peut différer du prix actuel du produit)
     */
    @NotNull(message = "Le prix unitaire est obligatoire")
    @Column(name = "prix_unitaire", nullable = false, precision = 15, scale = 4)
    private BigDecimal prixUnitaire;

    /**
     * Montant total de la ligne (quantité × prix unitaire)
     */
    @Column(name = "montant_ligne", precision = 15, scale = 4)
    private BigDecimal montantLigne;

    @Column(name = "date_creation", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations

    /**
     * Relation avec CommandeFournisseur
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_fournisseur_id", nullable = false)
    private CommandeFournisseur commandeFournisseur;

    /**
     * Relation avec Produit
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    /**
     * Met à jour automatiquement la date de modification et calcule le montant lors des mises à jour
     */
    @PreUpdate
    public void preUpdate() {
        this.dateModification = LocalDateTime.now();
        calculerMontantLigne();
    }

    /**
     * Initialise les valeurs par défaut et calcule le montant lors de la persistance
     */
    @PrePersist
    public void prePersist() {
        if (this.dateCreation == null) {
            this.dateCreation = LocalDateTime.now();
        }
        calculerMontantLigne();
    }

    /**
     * Calcule le montant de la ligne (quantité × prix unitaire)
     */
    public void calculerMontantLigne() {
        if (quantite != null && prixUnitaire != null) {
            this.montantLigne = prixUnitaire.multiply(BigDecimal.valueOf(quantite));
        }
    }

    /**
     * Recalcule et retourne le montant de la ligne
     */
    public BigDecimal getMontantLigne() {
        if (montantLigne == null) {
            calculerMontantLigne();
        }
        return montantLigne != null ? montantLigne : BigDecimal.ZERO;
    }
}
