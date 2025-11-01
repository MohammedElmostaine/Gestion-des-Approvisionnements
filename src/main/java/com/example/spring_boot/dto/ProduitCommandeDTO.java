package com.example.spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO pour la relation Produit-Commande
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitCommandeDTO {
    private Long produitId;
    private Integer quantite;
    private BigDecimal prixUnitaire;
}

