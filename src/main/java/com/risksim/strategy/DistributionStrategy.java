package com.risksim.strategy;

public interface DistributionStrategy {
    double sampleLoss(double min, double max);
}
