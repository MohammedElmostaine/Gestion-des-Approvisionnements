package com.example.spring_boot.model.enums;

/**
 * Enum représentant les différents statuts d'une commande fournisseur
 */
public enum StatutCommande {

    EN_ATTENTE("En attente", "La commande a été créée mais n'a pas encore été validée"),
    VALIDEE("Validée", "La commande a été validée et est en cours de traitement"),
    LIVREE("Livrée", "La commande a été livrée et réceptionnée"),
    ANNULEE("Annulée", "La commande a été annulée");

    private final String libelle;
    private final String description;

    StatutCommande(String libelle, String description) {
        this.libelle = libelle;
        this.description = description;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return libelle;
    }

    /**
     * Permet de récupérer un StatutCommande à partir de son libellé
     *
     * @param libelle Le libellé du statut
     * @return Le StatutCommande correspondant
     * @throws IllegalArgumentException Si aucun statut ne correspond au libellé
     */
    public static StatutCommande fromLibelle(String libelle) {
        for (StatutCommande statut : values()) {
            if (statut.libelle.equals(libelle)) {
                return statut;
            }
        }
        throw new IllegalArgumentException("Aucun statut trouvé pour le libellé : " + libelle);
    }

    /**
     * Vérifie si le statut permet la modification de la commande
     *
     * @return true si la commande peut être modifiée, false sinon
     */
    public boolean isModifiable() {
        return this == EN_ATTENTE;
    }

    /**
     * Vérifie si le statut permet l'annulation de la commande
     *
     * @return true si la commande peut être annulée, false sinon
     */
    public boolean isAnnulable() {
        return this == EN_ATTENTE || this == VALIDEE;
    }
}
