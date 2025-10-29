package com.example.spring_boot.model.enums;

/**
 * Enum représentant les différentes méthodes de valorisation du stock
 */
public enum ValuationMethod {

    FIFO("FIFO", "First In First Out", "Premier Entré Premier Sorti - La valorisation se fait au coût des premiers achats"),
    CUMP("CUMP", "Coût Unitaire Moyen Pondéré", "La valorisation se fait au coût unitaire moyen pondéré");

    private final String code;
    private final String libelle;
    private final String description;

    ValuationMethod(String code, String libelle, String description) {
        this.code = code;
        this.libelle = libelle;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return code + " - " + libelle;
    }

    /**
     * Permet de récupérer une ValuationMethod à partir de son code
     *
     * @param code Le code de la méthode de valorisation
     * @return La ValuationMethod correspondante
     * @throws IllegalArgumentException Si aucune méthode ne correspond au code
     */
    public static ValuationMethod fromCode(String code) {
        for (ValuationMethod method : values()) {
            if (method.code.equalsIgnoreCase(code)) {
                return method;
            }
        }
        throw new IllegalArgumentException("Aucune méthode de valorisation trouvée pour le code : " + code);
    }

    /**
     * Permet de récupérer une ValuationMethod à partir de son libellé
     *
     * @param libelle Le libellé de la méthode de valorisation
     * @return La ValuationMethod correspondante
     * @throws IllegalArgumentException Si aucune méthode ne correspond au libellé
     */
    public static ValuationMethod fromLibelle(String libelle) {
        for (ValuationMethod method : values()) {
            if (method.libelle.equals(libelle)) {
                return method;
            }
        }
        throw new IllegalArgumentException("Aucune méthode de valorisation trouvée pour le libellé : " + libelle);
    }

    /**
     * Vérifie si la méthode utilise les coûts historiques dans l'ordre chronologique
     *
     * @return true pour FIFO, false pour CUMP
     */
    public boolean isChronological() {
        return this == FIFO;
    }

    /**
     * Vérifie si la méthode utilise un coût moyen
     *
     * @return true pour CUMP, false pour FIFO
     */
    public boolean isAverage() {
        return this == CUMP;
    }
}
