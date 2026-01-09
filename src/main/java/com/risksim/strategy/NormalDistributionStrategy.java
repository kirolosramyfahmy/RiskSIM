package com.risksim.strategy;

import java.util.Random;

public class NormalDistributionStrategy implements DistributionStrategy {
    private final Random random = new Random();

    @Override
    public double sampleLoss(double min, double max) {
        // On suppose que la moyenne est au centre, et l'écart-type couvre la plage (6 sigma)
        double mean = (min + max) / 2.0;
        double stdev = (max - min) / 6.0;
        
        double value = random.nextGaussian() * stdev + mean;
        // On borne les valeurs
        return Math.max(min, Math.min(max, value));
    }
}
