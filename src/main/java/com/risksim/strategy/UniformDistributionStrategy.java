package com.risksim.strategy;

import java.util.Random;

public class UniformDistributionStrategy implements DistributionStrategy {
    private final Random random = new Random();

    @Override
    public double sampleLoss(double min, double max) {
        return min + (random.nextDouble() * (max - min));
    }
}
