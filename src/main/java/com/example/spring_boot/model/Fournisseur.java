package com.example.spring_boot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entité représentant un fournisseur
 */
@Entity
@Table(name = "fournisseurs", indexes = {
    @Index(name = "idx_fournisseur_email", columnList = "email"),
    @Index(name = "idx_fournisseur_ice", columnList = "ice"),
    @Index(name = "idx_fournisseur_societe", columnList = "societe")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Le nom de la société est obligatoire")
    @Column(name = "societe", nullable = false, length = 200)
    private String societe;

    @Column(name = "adresse", length = 500)
    private String adresse;

    @Column(name = "contact", length = 100)
    private String contact;

    @Email(message = "L'email doit avoir un format valide")
    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "ville", length = 100)
    private String ville;

    @Column(name = "ice", length = 15, unique = true)
    private String ice; // Identifiant Commun de l'Entreprise

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @Column(name = "pays", length = 50)
    @Builder.Default
    private String pays = "Maroc";

    @Column(name = "actif")
    @Builder.Default
    private Boolean actif = true;

    @Column(name = "date_creation", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "commentaires", length = 1000)
    private String commentaires;

    // Relation avec les commandes fournisseur
    @OneToMany(mappedBy = "fournisseur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CommandeFournisseur> commandes;

    /**
     * Met à jour automatiquement la date de modification lors des mises à jour
     */
    @PreUpdate
    public void preUpdate() {
        this.dateModification = LocalDateTime.now();
    }

    /**
     * Initialise la date de création lors de la persistance
     */
    @PrePersist
    public void prePersist() {
        if (this.dateCreation == null) {
            this.dateCreation = LocalDateTime.now();
        }
        if (this.actif == null) {
            this.actif = true;
        }
        if (this.pays == null || this.pays.isEmpty()) {
            this.pays = "Maroc";
        }
    }

    /**
     * Retourne le nom d'affichage du fournisseur
     *
     * @return Le nom de la société ou "Fournisseur sans nom" si null
     */
    public String getNomAffichage() {
        return societe != null && !societe.trim().isEmpty() ? societe : "Fournisseur sans nom";
    }

    /**
     * Vérifie si le fournisseur est actif
     *
     * @return true si le fournisseur est actif, false sinon
     */
    public boolean isActif() {
        return actif != null && actif;
    }

    /**
     * Active le fournisseur
     */
    public void activer() {
        this.actif = true;
        this.dateModification = LocalDateTime.now();
    }

    /**
     * Désactive le fournisseur
     */
    public void desactiver() {
        this.actif = false;
        this.dateModification = LocalDateTime.now();
    }

    /**
     * Retourne l'adresse complète formatée
     *
     * @return L'adresse complète du fournisseur
     */
    public String getAdresseComplete() {
        StringBuilder sb = new StringBuilder();

        if (adresse != null && !adresse.trim().isEmpty()) {
            sb.append(adresse);
        }

        if (codePostal != null && !codePostal.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(codePostal);
        }

        if (ville != null && !ville.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(ville);
        }

        if (pays != null && !pays.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(pays);
        }

        return sb.toString();
    }

    @Override
    public String toString() {
        return "Fournisseur{" +
                "id=" + id +
                ", societe='" + societe + '\'' +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                ", ice='" + ice + '\'' +
                ", actif=" + actif +
                '}';
    }
}
