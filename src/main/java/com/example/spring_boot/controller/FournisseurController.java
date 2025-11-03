package com.example.spring_boot.controller;

import com.example.spring_boot.model.Fournisseur;
import com.example.spring_boot.repository.FournisseurRepository;



import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contrôleur REST pour la gestion des fournisseurs
 */
@RestController
@RequestMapping("/api/fournisseurs")
public class FournisseurController {

    @Autowired
    private FournisseurRepository fournisseurRepository;

    /**
     * Lister tous les fournisseurs avec pagination
     */
    @GetMapping
    public ResponseEntity<Page<Fournisseur>> getAllFournisseurs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "societe") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String societe,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String pays,
            @RequestParam(required = false) Boolean actif
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Fournisseur> fournisseurs = fournisseurRepository.findWithFilters(
                societe, ville, pays, actif, pageable
        );

        return ResponseEntity.ok(fournisseurs);
    }

    /**
     * Recherche globale dans les fournisseurs
     */
    @GetMapping("/search")
    public ResponseEntity<Page<Fournisseur>> searchFournisseurs(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("societe"));
        Page<Fournisseur> results = fournisseurRepository.findByGlobalSearch(q, pageable);
        return ResponseEntity.ok(results);
    }

    /**
     * Obtenir un fournisseur par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Fournisseur> getFournisseurById(
            @PathVariable Long id
    ) {
        Optional<Fournisseur> fournisseur = fournisseurRepository.findById(id);
        return fournisseur.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Créer un nouveau fournisseur
     */
    @PostMapping
    public ResponseEntity<?> createFournisseur(@Valid @RequestBody Fournisseur fournisseur) {
        // Vérifications d'unicité
        if (fournisseur.getIce() != null && fournisseurRepository.existsByIce(fournisseur.getIce())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Un fournisseur avec cet ICE existe déjà");
        }

        if (fournisseur.getEmail() != null && fournisseurRepository.existsByEmail(fournisseur.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Un fournisseur avec cet email existe déjà");
        }

        Fournisseur savedFournisseur = fournisseurRepository.save(fournisseur);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedFournisseur);
    }

    /**
     * Mettre à jour un fournisseur
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFournisseur(
            @PathVariable Long id,
            @Valid @RequestBody Fournisseur fournisseurDetails
    ) {
        Optional<Fournisseur> optionalFournisseur = fournisseurRepository.findById(id);

        if (optionalFournisseur.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Fournisseur fournisseur = optionalFournisseur.get();

        // Vérifications d'unicité (exclure le fournisseur actuel)
        if (fournisseurDetails.getIce() != null &&
            !fournisseurDetails.getIce().equals(fournisseur.getIce()) &&
            fournisseurRepository.existsByIce(fournisseurDetails.getIce())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Un autre fournisseur avec cet ICE existe déjà");
        }

        if (fournisseurDetails.getEmail() != null &&
            !fournisseurDetails.getEmail().equals(fournisseur.getEmail()) &&
            fournisseurRepository.existsByEmail(fournisseurDetails.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Un autre fournisseur avec cet email existe déjà");
        }

        // Mise à jour des champs
        fournisseur.setSociete(fournisseurDetails.getSociete());
        fournisseur.setAdresse(fournisseurDetails.getAdresse());
        fournisseur.setContact(fournisseurDetails.getContact());
        fournisseur.setEmail(fournisseurDetails.getEmail());
        fournisseur.setTelephone(fournisseurDetails.getTelephone());
        fournisseur.setVille(fournisseurDetails.getVille());
        fournisseur.setIce(fournisseurDetails.getIce());
        fournisseur.setCodePostal(fournisseurDetails.getCodePostal());
        fournisseur.setPays(fournisseurDetails.getPays());
        fournisseur.setActif(fournisseurDetails.getActif());
        fournisseur.setCommentaires(fournisseurDetails.getCommentaires());

        Fournisseur updatedFournisseur = fournisseurRepository.save(fournisseur);
        return ResponseEntity.ok(updatedFournisseur);
    }

    /**
     * Supprimer un fournisseur (soft delete - désactiver)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFournisseur(
            @PathVariable Long id
    ) {
        Optional<Fournisseur> optionalFournisseur = fournisseurRepository.findById(id);

        if (optionalFournisseur.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Fournisseur fournisseur = optionalFournisseur.get();
        fournisseur.desactiver();
        fournisseurRepository.save(fournisseur);

        return ResponseEntity.ok().body("Fournisseur désactivé avec succès");
    }

    /**
     * Activer un fournisseur
     */
    @PatchMapping("/{id}/activate")
    public ResponseEntity<?> activateFournisseur(
            @PathVariable Long id
    ) {
        Optional<Fournisseur> optionalFournisseur = fournisseurRepository.findById(id);

        if (optionalFournisseur.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Fournisseur fournisseur = optionalFournisseur.get();
        fournisseur.activer();
        fournisseurRepository.save(fournisseur);

        return ResponseEntity.ok().body("Fournisseur activé avec succès");
    }

    /**
     * Obtenir les fournisseurs actifs uniquement
     */
    @GetMapping("/actifs")
    public ResponseEntity<List<Fournisseur>> getFournisseursActifs() {
        List<Fournisseur> fournisseursActifs = fournisseurRepository.findByActifTrue();
        return ResponseEntity.ok(fournisseursActifs);
    }

    /**
     * Statistiques des fournisseurs
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        long total = fournisseurRepository.count();
        long actifs = fournisseurRepository.countByActifTrue();

        return ResponseEntity.ok().body(Map.of(
                "total", total,
                "actifs", actifs,
                "inactifs", total - actifs
        ));
    }
}

