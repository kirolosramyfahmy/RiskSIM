package com.risksim.service;

import com.risksim.model.Contract;
import com.risksim.model.SimulationResult;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MonteCarloEngine {
    private final SimulationService simulationService;
    private final int iterations;
    private Consumer<Double> onProgress;

    public MonteCarloEngine(SimulationService simulationService, int iterations) {
        this.simulationService = simulationService;
        this.iterations = iterations;
    }

    public void setProgressCallback(Consumer<Double> onProgress) {
        this.onProgress = onProgress;
    }

    public MCResult run(Contract contract) {
        ConcurrentHashMap<String, DoubleAdder> totalLossByRisk = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, LongAdder> occurrenceCountByRisk = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, SimulationResult> referenceResults = new ConcurrentHashMap<>();
        
        // Les catégories pour l'histogramme
        List<String> bins = Arrays.asList("0 €", "< 10k €", "10k-100k", "100k-1M", "> 1M €");
        ConcurrentHashMap<String, LongAdder> histogramCounts = new ConcurrentHashMap<>();
        bins.forEach(b -> histogramCounts.put(b, new LongAdder()));
        
        AtomicInteger progressCounter = new AtomicInteger(0);

        // Calcul en parallèle (ça va plus vite)
        List<Double> scenarioLosses = IntStream.range(0, iterations)
            .parallel()
            .mapToObj(i -> {
                List<SimulationResult> runResults = simulationService.runSimulation(contract);
                double dailyLoss = 0;
                for (SimulationResult res : runResults) {
                    totalLossByRisk.computeIfAbsent(res.getRiskName(), k -> new DoubleAdder()).add(res.getFinancialLoss());
                    if (res.isOccurred()) {
                        occurrenceCountByRisk.computeIfAbsent(res.getRiskName(), k -> new LongAdder()).increment();
                    }
                    dailyLoss += res.getFinancialLoss();
                    referenceResults.putIfAbsent(res.getRiskName(), res);
                }
                
                // On range dans les cases de l'histo
                String bin;
                if (dailyLoss == 0) bin = "0 €";
                else if (dailyLoss < 10000) bin = "< 10k €";
                else if (dailyLoss < 100000) bin = "10k-100k";
                else if (dailyLoss < 1000000) bin = "100k-1M";
                else bin = "> 1M €";
                histogramCounts.get(bin).increment();
                
                // On update la progression tous les 100 tours pour pas freeze l'UI
                int current = progressCounter.incrementAndGet();
                if (onProgress != null && current % 100 == 0) {
                    onProgress.accept((double) current / iterations);
                }

                return dailyLoss;
            })
            .collect(Collectors.toList());

        // On rassemble tout
        double grandTotalLoss = scenarioLosses.stream().mapToDouble(Double::doubleValue).sum();
        double maxScenarioLoss = scenarioLosses.stream().mapToDouble(Double::doubleValue).max().orElse(0);

        List<SimulationResult> avgResults = new ArrayList<>();
        for (String riskName : referenceResults.keySet()) {
            SimulationResult ref = referenceResults.get(riskName);
            double avgLoss = totalLossByRisk.get(riskName).sum() / iterations;
            int count = occurrenceCountByRisk.containsKey(riskName) ? occurrenceCountByRisk.get(riskName).intValue() : 0;
            double freq = (double) count / iterations;
            
            SimulationResult hybrid = new SimulationResult(
                ref.getContractId(),
                riskName,
                count > 0, 
                avgLoss,
                ref.getProbability(),
                ref.getPotentialMaxLoss(),
                contract.getInsuredValue()
            );
            hybrid.setObservedFrequency(freq);
            avgResults.add(hybrid);
        }

        Map<String, Integer> histogramMap = new LinkedHashMap<>();
        bins.forEach(b -> histogramMap.put(b, histogramCounts.get(b).intValue()));

        MCResult res = new MCResult();
        res.setAvgResults(avgResults);
        res.setHistogram(histogramMap);
        res.setAvgTotalLoss(grandTotalLoss / iterations);
        res.setMaxScenarioLoss(maxScenarioLoss);
        
        return res;
    }
    
    // DTO pour renvoyer tout ça proprement
    public static class MCResult {
        private List<SimulationResult> avgResults;
        private Map<String, Integer> histogram;
        private double avgTotalLoss;
        private double maxScenarioLoss;
        
        public List<SimulationResult> getAvgResults() { return avgResults; }
        public void setAvgResults(List<SimulationResult> avgResults) { this.avgResults = avgResults; }
        public Map<String, Integer> getHistogram() { return histogram; }
        public void setHistogram(Map<String, Integer> histogram) { this.histogram = histogram; }
        public double getAvgTotalLoss() { return avgTotalLoss; }
        public void setAvgTotalLoss(double avgTotalLoss) { this.avgTotalLoss = avgTotalLoss; }
        public double getMaxScenarioLoss() { return maxScenarioLoss; }
        public void setMaxScenarioLoss(double maxScenarioLoss) { this.maxScenarioLoss = maxScenarioLoss; }
    }
}
