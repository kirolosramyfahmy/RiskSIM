package com.risksim.model;

public enum RiskSeverity {
    LOW("Faible"), 
    MEDIUM("Moyenne"), 
    HIGH("Majeur"), 
    CRITICAL("Critique");

    private final String label;

    RiskSeverity(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // Logique métier dynamique basée sur le ratio Coût/Limite
    public static RiskSeverity calculate(double loss, double contractLimit) {
        if (contractLimit <= 0) return LOW; // Sécurité
        
        double ratio = loss / contractLimit;
        
        if (ratio >= 0.05) return CRITICAL; // > 5%
        if (ratio >= 0.01) return MEDIUM;   // 1% à 5% -> Moyen
        return LOW;                         // < 1% -> Faible
    }
}
