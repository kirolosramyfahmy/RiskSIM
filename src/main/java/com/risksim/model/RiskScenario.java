package com.risksim.model;

public class RiskScenario {
    private String name;
    private double probability; // entre 0.0 et 1.0
    private double minImpact;
    private double maxImpact;

    public RiskScenario() {}

    public RiskScenario(String name, double probability, double minImpact, double maxImpact) {
        this.name = name;
        this.probability = probability;
        this.minImpact = minImpact;
        this.maxImpact = maxImpact;
    }

    public double calculateExpectedLoss() {
        return probability * ((minImpact + maxImpact) / 2);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getProbability() { return probability; }
    public void setProbability(double probability) { this.probability = probability; }

    public double getMinImpact() { return minImpact; }
    public void setMinImpact(double minImpact) { this.minImpact = minImpact; }

    public double getMaxImpact() { return maxImpact; }
    public void setMaxImpact(double maxImpact) { this.maxImpact = maxImpact; }
}
