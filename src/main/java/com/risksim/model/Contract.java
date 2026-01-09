package com.risksim.model;

import java.util.UUID;

public class Contract {
    private String id;
    private String clientName; // Juste pour l'affichage, pas prise de tête avec les liens
    private String type; // ex: "Auto", "Immo", "Responsabilité Civile"
    private double insuredValue;
    private double monthlyPremium;

    public Contract() {}

    public Contract(String type, double insuredValue, double monthlyPremium) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.insuredValue = insuredValue;
        this.monthlyPremium = monthlyPremium;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getInsuredValue() { return insuredValue; }
    public void setInsuredValue(double insuredValue) { this.insuredValue = insuredValue; }

    public double getMonthlyPremium() { return monthlyPremium; }
    public void setMonthlyPremium(double monthlyPremium) { this.monthlyPremium = monthlyPremium; }

    @Override
    public String toString() {
        return type + " - " + insuredValue + "€";
    }
}
