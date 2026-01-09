package com.risksim.strategy;

import java.util.Random;

public class BernoulliFrequencyStrategy implements FrequencyStrategy {
    private final Random random = new Random();

    @Override
    public boolean shouldOccur(double probability) {
        return random.nextDouble() < probability;
    }
}
