package com.example.spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour Fournisseur
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FournisseurDTO {
    private Long id;
    private String societe;
    private String adresse;
    private String contact;
    private String email;
    private String telephone;
    private String ville;
    private String ice;
}

