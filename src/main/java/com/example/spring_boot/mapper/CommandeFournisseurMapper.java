package com.example.spring_boot.mapper;

import com.example.spring_boot.dto.CommandeFournisseurDTO;
import com.example.spring_boot.dto.ProduitCommandeDTO;
import com.example.spring_boot.model.CommandeFournisseur;
import com.example.spring_boot.model.CommandeProduit;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CommandeFournisseurMapper {

    @Mapping(source = "fournisseur.id", target = "fournisseurId")
    @Mapping(source = "commandeProduits", target = "produits")
    CommandeFournisseurDTO toDto(CommandeFournisseur commandeFournisseur);

    @Mapping(source = "fournisseurId", target = "fournisseur.id")
    @Mapping(source = "produits", target = "commandeProduits")
    CommandeFournisseur toEntity(CommandeFournisseurDTO commandeFournisseurDTO);

    ProduitCommandeDTO commandeProduitToProduitCommandeDTO(CommandeProduit commandeProduit);

    @Mapping(target = "commandeFournisseur", ignore = true)
    CommandeProduit produitCommandeDTOToCommandeProduit(ProduitCommandeDTO produitCommandeDTO);

    @AfterMapping
    default void afterToDto(CommandeFournisseur entity, @MappingTarget CommandeFournisseurDTO dto) {
        if (entity.getCommandeProduits() != null) {
            dto.setProduits(entity.getCommandeProduits().stream()
                    .map(this::commandeProduitToProduitCommandeDTO)
                    .collect(Collectors.toList()));
        }
    }

    @AfterMapping
    default void afterToEntity(CommandeFournisseurDTO dto, @MappingTarget CommandeFournisseur entity) {
        if (dto.getProduits() != null) {
            entity.setCommandeProduits(dto.getProduits().stream()
                    .map(this::produitCommandeDTOToCommandeProduit)
                    .collect(Collectors.toSet()));
            entity.getCommandeProduits().forEach(cp -> cp.setCommandeFournisseur(entity));
        }
        entity.calculerMontantTotal();
    }
}

