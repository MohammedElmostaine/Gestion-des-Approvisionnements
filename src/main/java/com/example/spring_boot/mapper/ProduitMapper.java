package com.example.spring_boot.mapper;

import com.example.spring_boot.dto.ProduitDTO;
import com.example.spring_boot.model.Produit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProduitMapper {
    ProduitDTO toDto(Produit produit);
    Produit toEntity(ProduitDTO produitDTO);
}

