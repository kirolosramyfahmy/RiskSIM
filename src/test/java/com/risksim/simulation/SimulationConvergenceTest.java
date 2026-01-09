package com.risksim.simulation;

import com.risksim.strategy.UniformDistributionStrategy;
import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class SimulationConvergenceTest {

    @Test
    void testProbabilityConvergence() {
        int iterations = 100_000;
        double probability = 0.30;
        int occurrences = 0;
        Random random = new Random();

        for (int i = 0; i < iterations; i++) {
            if (random.nextDouble() < probability) {
                occurrences++;
            }
        }

        double observedFreq = (double) occurrences / iterations;
        double diff = Math.abs(observedFreq - probability);

        // En gros, l'analyse d'erreur dit que 0.5% c'est large pour cette taille d'échantillon.
        
        System.out.printf("Observed: %.4f, Target: %.4f, Diff: %.4f%n", observedFreq, probability, diff);
        assertTrue(diff < 0.005, "Frequency deviation should be low (<0.5%)");
    }

    @Test
    void testLossDistributionConvergence() {
        UniformDistributionStrategy strategy = new UniformDistributionStrategy();
        int iterations = 100_000;
        double min = 10_000;
        double max = 20_000;
        double sum = 0;

        for (int i = 0; i < iterations; i++) {
            sum += strategy.sampleLoss(min, max);
        }

        double average = sum / iterations;
        double expected = (min + max) / 2.0;
        double error = Math.abs(average - expected) / expected;
        
        System.out.println("Loss Mean Error: " + (error * 100) + "%");
        assertTrue(error < 0.005, "Loss mean should converge to expected value");
    }
}
