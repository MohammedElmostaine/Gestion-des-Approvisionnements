package com.example.spring_boot.dto;

import com.example.spring_boot.model.enums.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour CommandeFournisseur
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeFournisseurDTO {
    private Long id;
    private LocalDate dateCommande;
    private StatutCommande statut;
    private BigDecimal montantTotal;
    private Long fournisseurId;
    private List<ProduitCommandeDTO> produits;
}

