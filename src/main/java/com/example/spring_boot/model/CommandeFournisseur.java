package com.example.spring_boot.model;

import com.example.spring_boot.model.enums.StatutCommande;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entité représentant une commande fournisseur
 */
@Entity
@Table(name = "commande_fournisseur", indexes = {
    @Index(name = "idx_commande_numero", columnList = "numero_commande"),
    @Index(name = "idx_commande_date", columnList = "date_commande"),
    @Index(name = "idx_commande_statut", columnList = "statut"),
    @Index(name = "idx_commande_fournisseur", columnList = "fournisseur_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_commande", unique = true, nullable = false, length = 50)
    private String numeroCommande;

    @NotNull(message = "La date de commande est obligatoire")
    @Column(name = "date_commande", nullable = false)
    private LocalDate dateCommande;

    @Column(name = "date_livraison_prevue")
    private LocalDate dateLivraisonPrevue;

    @Column(name = "date_livraison_effective")
    private LocalDate dateLivraisonEffective;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    @Builder.Default
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Column(name = "montant_total", precision = 15, scale = 4)
    private BigDecimal montantTotal;

    @Column(name = "commentaires", length = 1000)
    private String commentaires;

    @Column(name = "date_creation", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations

    /**
     * Relation avec le fournisseur
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    /**
     * Relation ManyToMany avec Produit via entité intermédiaire CommandeProduit
     */
    @OneToMany(mappedBy = "commandeFournisseur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<CommandeProduit> commandeProduits = new HashSet<>();

    /**
     * Relation OneToMany avec MouvementStock
     */
    @OneToMany(mappedBy = "commandeFournisseur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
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
        if (this.statut == null) {
            this.statut = StatutCommande.EN_ATTENTE;
        }
        if (this.dateCommande == null) {
            this.dateCommande = LocalDate.now();
        }
        // Génération automatique du numéro de commande si absent
        if (this.numeroCommande == null || this.numeroCommande.isEmpty()) {
            this.numeroCommande = "CMD-" + System.currentTimeMillis();
        }
    }

    /**
     * Calcule le montant total de la commande à partir des produits
     */
    public void calculerMontantTotal() {
        if (commandeProduits != null && !commandeProduits.isEmpty()) {
            this.montantTotal = commandeProduits.stream()
                .map(CommandeProduit::getMontantLigne)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    /**
     * Vérifie si la commande peut être modifiée
     */
    public boolean isModifiable() {
        return statut != null && statut.isModifiable();
    }

    /**
     * Vérifie si la commande peut être annulée
     */
    public boolean isAnnulable() {
        return statut != null && statut.isAnnulable();
    }
}
