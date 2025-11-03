package com.example.spring_boot.controller;

import com.example.spring_boot.model.Fournisseur;
import com.example.spring_boot.model.enums.StatutCommande;
import com.example.spring_boot.model.enums.TypeMouvement;
import com.example.spring_boot.model.enums.ValuationMethod;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour les informations générales de l'application
 */
@RestController
@RequestMapping("/api")
public class AppInfoController {

    @Value("${spring.application.name:gestion-commandes-fournisseurs}")
    private String applicationName;

    @Value("${custom.stock.valuation.method:CUMP}")
    private String valuationMethod;

    /**
     * Informations générales sur l'application
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApplicationInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", applicationName);
        info.put("version", "1.0.0-SNAPSHOT");
        info.put("description", "Application de gestion des commandes fournisseurs avec valorisation CUMP");
        info.put("timestamp", LocalDateTime.now());
        info.put("features", Arrays.asList(
                "Gestion des fournisseurs",
                "Gestion des commandes",
                "Gestion des produits",
                "Valorisation du stock (CUMP/FIFO)",
                "Documentation API Swagger",
                "Base de données H2/PostgreSQL"
        ));
        info.put("stockValuationMethod", valuationMethod);

        return ResponseEntity.ok(info);
    }

    /**
     * Status de santé de l'application
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("application", applicationName);

        return ResponseEntity.ok(health);
    }

    /**
     * Liste des énumérations disponibles
     */
    @GetMapping("/enums")
    public ResponseEntity<Map<String, Object>> getEnums() {
        Map<String, Object> enums = new HashMap<>();

        // StatutCommande
        Map<String, Object> statutCommande = new HashMap<>();
        for (StatutCommande statut : StatutCommande.values()) {
            Map<String, String> details = new HashMap<>();
            details.put("libelle", statut.getLibelle());
            details.put("description", statut.getDescription());
            details.put("modifiable", String.valueOf(statut.isModifiable()));
            details.put("annulable", String.valueOf(statut.isAnnulable()));
            statutCommande.put(statut.name(), details);
        }
        enums.put("StatutCommande", statutCommande);

        // TypeMouvement
        Map<String, Object> typeMouvement = new HashMap<>();
        for (TypeMouvement type : TypeMouvement.values()) {
            Map<String, String> details = new HashMap<>();
            details.put("libelle", type.getLibelle());
            details.put("description", type.getDescription());
            details.put("impactPositif", String.valueOf(type.isPositiveImpact()));
            details.put("impactNegatif", String.valueOf(type.isNegativeImpact()));
            details.put("ajustement", String.valueOf(type.isAdjustment()));
            typeMouvement.put(type.name(), details);
        }
        enums.put("TypeMouvement", typeMouvement);

        // ValuationMethod
        Map<String, Object> valuationMethods = new HashMap<>();
        for (ValuationMethod method : ValuationMethod.values()) {
            Map<String, String> details = new HashMap<>();
            details.put("code", method.getCode());
            details.put("libelle", method.getLibelle());
            details.put("description", method.getDescription());
            details.put("chronologique", String.valueOf(method.isChronological()));
            details.put("moyenne", String.valueOf(method.isAverage()));
            valuationMethods.put(method.name(), details);
        }
        enums.put("ValuationMethod", valuationMethods);

        return ResponseEntity.ok(enums);
    }

    /**
     * Configuration actuelle
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfiguration() {
        Map<String, Object> config = new HashMap<>();
        config.put("applicationName", applicationName);
        config.put("stockValuationMethod", valuationMethod);
        config.put("timestamp", LocalDateTime.now());

        // Informations sur les méthodes de valorisation disponibles
        Map<String, String> methods = new HashMap<>();
        methods.put("CUMP", "Coût Unitaire Moyen Pondéré");
        methods.put("FIFO", "First In First Out (Premier Entré Premier Sorti)");
        config.put("availableValuationMethods", methods);

        return ResponseEntity.ok(config);
    }
}
