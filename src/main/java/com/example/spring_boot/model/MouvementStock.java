package com.example.spring_boot.model;

import com.example.spring_boot.model.enums.TypeMouvement;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant un mouvement de stock
 */
@Entity
@Table(name = "mouvement_stock", indexes = {
    @Index(name = "idx_mouvement_date", columnList = "date_mouvement"),
    @Index(name = "idx_mouvement_type", columnList = "type"),
    @Index(name = "idx_mouvement_produit", columnList = "produit_id"),
    @Index(name = "idx_mouvement_commande", columnList = "commande_fournisseur_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull(message = "La date du mouvement est obligatoire")
    @Column(name = "date_mouvement", nullable = false)
    @Builder.Default
    private LocalDateTime dateMouvement = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TypeMouvement type;

    @NotNull(message = "La quantité est obligatoire")
    @Column(name = "quantite", nullable = false)
    private Integer quantite;

    /**
     * Coût unitaire appliqué lors de l'entrée (pour valorisation CUMP/FIFO)
     */
    @Column(name = "cout_unitaire_applique", precision = 15, scale = 4)
    private BigDecimal coutUnitaireApplique;

    /**
     * Commentaire ou description du mouvement
     */
    @Column(name = "commentaire", length = 500)
    private String commentaire;

    @Column(name = "date_creation", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    // Relations

    /**
     * Relation avec le produit (obligatoire)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    /**
     * Relation avec la commande fournisseur (nullable - peut être un ajustement manuel)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_fournisseur_id")
    private CommandeFournisseur commandeFournisseur;

    /**
     * Initialise les valeurs par défaut lors de la persistance
     */
    @PrePersist
    public void prePersist() {
        if (this.dateMouvement == null) {
            this.dateMouvement = LocalDateTime.now();
        }
        if (this.dateCreation == null) {
            this.dateCreation = LocalDateTime.now();
        }
    }

    /**
     * Détermine si le mouvement impacte positivement le stock
     */
    public boolean isEntree() {
        return type != null && type.isPositiveImpact();
    }

    /**
     * Détermine si le mouvement impacte négativement le stock
     */
    public boolean isSortie() {
        return type != null && type.isNegativeImpact();
    }

    /**
     * Détermine si c'est un ajustement
     */
    public boolean isAjustement() {
        return type != null && type.isAdjustment();
    }

    /**
     * Calcule l'impact sur le stock (positif pour entrée, négatif pour sortie)
     */
    public Integer getImpactStock() {
        if (quantite == null || type == null) {
            return 0;
        }

        switch (type) {
            case ENTREE:
                return quantite;
            case SORTIE:
                return -quantite;
            case AJUSTEMENT:
                return quantite; // L'ajustement peut être positif ou négatif
            default:
                return 0;
        }
    }

    /**
     * Calcule la valeur du mouvement (quantité × coût unitaire)
     */
    public BigDecimal getValeurMouvement() {
        if (quantite == null || coutUnitaireApplique == null) {
            return BigDecimal.ZERO;
        }
        return coutUnitaireApplique.multiply(BigDecimal.valueOf(Math.abs(quantite)));
    }

    /**
     * Vérifie si le mouvement est lié à une commande
     */
    public boolean isLieACommande() {
        return commandeFournisseur != null;
    }
}
