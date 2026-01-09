package com.risksim.model;

import java.time.LocalDateTime;

public class SimulationResult {
    private String contractId;
    private String riskName;
    private boolean occurred;
    private double financialLoss;
    private LocalDateTime timestamp;
    private double probability;
    private double potentialMaxLoss;
    private double observedFrequency; // For Monte Carlo
    private double contractLimit;

    public SimulationResult(String contractId, String riskName, boolean occurred, double financialLoss, double probability, double potentialMaxLoss, double contractLimit) {
        this.contractId = contractId;
        this.riskName = riskName;
        this.occurred = occurred;
        this.financialLoss = financialLoss;
        this.probability = probability;
        this.potentialMaxLoss = potentialMaxLoss;
        this.contractLimit = contractLimit;
        this.timestamp = LocalDateTime.now();
        this.observedFrequency = occurred ? 1.0 : 0.0;
    }
    
    public void setObservedFrequency(double freq) { this.observedFrequency = freq; }

    // Getters
    public String getContractId() { return contractId; }
    public String getRiskName() { return riskName; }
    public boolean isOccurred() { return occurred; }
    public double getFinancialLoss() { return financialLoss; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getProbability() { return probability; }
    public double getObservedFrequency() { return observedFrequency; }
    public double getContractLimit() { return contractLimit; }
    public double getPotentialMaxLoss() { return potentialMaxLoss; }
    
    public String getSeverity() {
        return RiskSeverity.calculate(financialLoss, contractLimit).getLabel();
    }
}
