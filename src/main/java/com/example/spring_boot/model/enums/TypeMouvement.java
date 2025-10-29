package com.example.spring_boot.model.enums;

/**
 * Enum représentant les différents types de mouvements de stock
 */
public enum TypeMouvement {

    ENTREE("Entrée", "Mouvement d'entrée de stock (réception, retour client, etc.)"),
    SORTIE("Sortie", "Mouvement de sortie de stock (vente, consommation, etc.)"),
    AJUSTEMENT("Ajustement", "Ajustement de stock (inventaire, correction d'erreur, etc.)");

    private final String libelle;
    private final String description;

    TypeMouvement(String libelle, String description) {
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
     * Permet de récupérer un TypeMouvement à partir de son libellé
     *
     * @param libelle Le libellé du type de mouvement
     * @return Le TypeMouvement correspondant
     * @throws IllegalArgumentException Si aucun type ne correspond au libellé
     */
    public static TypeMouvement fromLibelle(String libelle) {
        for (TypeMouvement type : values()) {
            if (type.libelle.equals(libelle)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Aucun type de mouvement trouvé pour le libellé : " + libelle);
    }

    /**
     * Détermine si le mouvement impacte positivement le stock
     *
     * @return true si le mouvement augmente le stock, false sinon
     */
    public boolean isPositiveImpact() {
        return this == ENTREE;
    }

    /**
     * Détermine si le mouvement impacte négativement le stock
     *
     * @return true si le mouvement diminue le stock, false sinon
     */
    public boolean isNegativeImpact() {
        return this == SORTIE;
    }

    /**
     * Détermine si le mouvement est un ajustement (peut être positif ou négatif)
     *
     * @return true si c'est un ajustement, false sinon
     */
    public boolean isAdjustment() {
        return this == AJUSTEMENT;
    }
}
