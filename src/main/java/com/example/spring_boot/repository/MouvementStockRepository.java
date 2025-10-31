package com.example.spring_boot.repository;

import com.example.spring_boot.model.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {
    List<MouvementStock> findByProduitId(Long produitId);
    List<MouvementStock> findByCommandeFournisseurId(Long commandeId);
}
