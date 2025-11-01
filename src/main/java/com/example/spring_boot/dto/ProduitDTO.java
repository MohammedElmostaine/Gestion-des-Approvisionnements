package com.example.spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO pour Produit
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitDTO {
    private Long id;
    private String nom;
    private String description;
    private BigDecimal prixUnitaire;
    private String categorie;
    private Integer stockActuel;
    private BigDecimal coutUnitaire;
}

