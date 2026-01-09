package com.risksim.strategy;

import java.util.Random;

public class ParetoDistributionStrategy implements DistributionStrategy {
    private final Random random = new Random();
    
    // Alpha : la forme de la courbe Pareto. 1.16 c'est genre la règle des 80-20.
    // Plus alpha est petit, plus la queue est lourde (donc plus de gros pépins).
    private final double alpha; 

    public ParetoDistributionStrategy() {
        this(1.5); // Valeur par défaut
    }
    
    public ParetoDistributionStrategy(double alpha) {
        this.alpha = alpha;
    }

    @Override
    public double sampleLoss(double minCost, double maxCost) {
        // Sampling par transformation inverse : x = xm / (U)^(1/alpha)
        // xm = coût mini
        double u = random.nextDouble();
        double loss = minCost / Math.pow(u, 1.0 / alpha);
        
        // En simu, on plafonne quand même au max, même pour les "fat tails",
        // donc ça devient un Pareto Tronqué en pratique.
        return Math.min(loss, maxCost);
    }
}
