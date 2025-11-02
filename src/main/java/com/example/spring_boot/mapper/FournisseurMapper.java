package com.example.spring_boot.mapper;

import com.example.spring_boot.dto.FournisseurDTO;
import com.example.spring_boot.model.Fournisseur;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FournisseurMapper {
    FournisseurDTO toDto(Fournisseur fournisseur);
    Fournisseur toEntity(FournisseurDTO fournisseurDTO);
}

