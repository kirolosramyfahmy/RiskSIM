package com.risksim.service;

import com.risksim.model.Contract;
import com.risksim.model.RiskScenario;
import com.risksim.model.SimulationResult;
import com.risksim.strategy.*;

import java.util.*;

public class SimulationService {
    private final Random random;
    private final Map<String, List<RiskScenario>> riskRegistry;
    private DistributionStrategy distributionStrategy;
    private FrequencyStrategy frequencyStrategy;
    private CorrelationService correlationService;

    public SimulationService() {
        this.random = new Random();
        this.riskRegistry = new HashMap<>();
        // Stratégie par défaut : Normale pour les risques classiques
        this.distributionStrategy = new NormalDistributionStrategy(); 
        this.frequencyStrategy = new BernoulliFrequencyStrategy();
        this.correlationService = new CorrelationService();
        
        initRisks();
    }
    
    public void setDistributionStrategy(DistributionStrategy strategy) {
        this.distributionStrategy = strategy;
    }
    
    public void setFrequencyStrategy(FrequencyStrategy strategy) {
        this.frequencyStrategy = strategy;
    }

    private void initRisks() {
        // Risques Auto
        List<RiskScenario> autoRisks = new ArrayList<>();
        autoRisks.add(new RiskScenario("Accident Responsable", 0.15, 200, 5000));
        autoRisks.add(new RiskScenario("Bris de Glace", 0.30, 50, 800));
        autoRisks.add(new RiskScenario("Vol", 0.05, 5000, 25000));
        riskRegistry.put("Auto", autoRisks);

        // Risques Habitation
        List<RiskScenario> homeRisks = new ArrayList<>();
        homeRisks.add(new RiskScenario("Dégât des Eaux", 0.20, 500, 10000));
        homeRisks.add(new RiskScenario("Incendie", 0.05, 10000, 200000));
        riskRegistry.put("Habitation", homeRisks);

        // Risques Industriels (Calibré pour contrat à 5M)
        List<RiskScenario> industrialRisks = new ArrayList<>();
        industrialRisks.add(new RiskScenario("Accident Travail", 0.20, 20_000, 150_000)); 
        industrialRisks.add(new RiskScenario("Cyber Attaque", 0.15, 150_000, 3_000_000)); // Min 150k > 1% (50k) -> Toujours Moyen/Critique
        industrialRisks.add(new RiskScenario("Panne Machine", 0.50, 10_000, 80_000)); 
        industrialRisks.add(new RiskScenario("Retard de Production", 0.10, 30_000, 200_000)); 
        riskRegistry.put("Industrie", industrialRisks);
    }
    
    public List<RiskScenario> getRisksForContractType(String type) {
        return riskRegistry.getOrDefault(type, new ArrayList<>());
    }

    public List<SimulationResult> runSimulation(Contract contract) {
        List<SimulationResult> results = new ArrayList<>();
        List<RiskScenario> scenarios = getRisksForContractType(contract.getType());
        List<String> occurredRisks = new ArrayList<>(); // Historique pour gérer les corrélations

        for (RiskScenario scenario : scenarios) {
            // 1. On applique les règles de corrélation
            double adjustedProb = correlationService.getAdjustedProbability(scenario, occurredRisks);
            
            // 2. Fréquence / Occurrence
            boolean doesOccur = frequencyStrategy.shouldOccur(adjustedProb);
            
            double loss = 0;
            if (doesOccur) {
                // 3. Distribution des Pertes (Choix de la stratégie)
                DistributionStrategy currentStrategy = distributionStrategy;
                if ("Cyber Attaque".equals(scenario.getName()) || "Incendie".equals(scenario.getName())) {
                     // On sort le Pareto pour les cata
                     currentStrategy = new ParetoDistributionStrategy(); 
                }
                
                loss = currentStrategy.sampleLoss(scenario.getMinImpact(), scenario.getMaxImpact());
                occurredRisks.add(scenario.getName());
            }

            results.add(new SimulationResult(
                contract.getId(), 
                scenario.getName(), 
                doesOccur, 
                loss, 
                adjustedProb, 
                scenario.getMaxImpact(),
                contract.getInsuredValue() // Limite dynamique pour la sévérité
            ));
        }
        return results;
    }
}
