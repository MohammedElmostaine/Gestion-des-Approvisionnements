package com.example.spring_boot.mapper;

import com.example.spring_boot.dto.MouvementStockDTO;
import com.example.spring_boot.model.MouvementStock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MouvementStockMapper {

    @Mapping(source = "produit.id", target = "produitId")
    @Mapping(source = "commandeFournisseur.id", target = "commandeId")
    MouvementStockDTO toDto(MouvementStock mouvementStock);

    @Mapping(source = "produitId", target = "produit.id")
    @Mapping(source = "commandeId", target = "commandeFournisseur.id")
    MouvementStock toEntity(MouvementStockDTO mouvementStockDTO);
}

