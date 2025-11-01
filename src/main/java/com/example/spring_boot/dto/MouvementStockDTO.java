package com.example.spring_boot.dto;

import com.example.spring_boot.model.enums.TypeMouvement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour MouvementStock
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementStockDTO {
    private Long id;
    private LocalDateTime dateMouvement;
    private TypeMouvement type;
    private Integer quantite;
    private Long produitId;
    private Long commandeId;
    private BigDecimal coutUnitaireApplique;
}

