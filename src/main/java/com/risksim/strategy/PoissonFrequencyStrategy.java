package com.risksim.strategy;

import java.util.Random;

public class PoissonFrequencyStrategy implements FrequencyStrategy {
    private final Random random = new Random();

    @Override
    public boolean shouldOccur(double probability) {
        // Approx Poisson : P(k > 0) = 1 - e^(-lambda)
        // On considère 'probability' comme le taux lambda pour la période.
        // Ou si c'est une proba stricte [0,1], on suppose qu'elle mappe vers le taux.
        // Méthode classique pour petits p : p ~ lambda.
        // Précision : P(Event)
        // Si on veut savoir "Est-ce arrivé selon la distri de Poisson ?" :
        // int k = getPoisson(probability); return k > 0;
        
        return getPoisson(probability) > 0;
    }

    private int getPoisson(double lambda) {
        double L = Math.exp(-lambda);
        double p = 1.0;
        int k = 0;

        do {
            k++;
            p *= random.nextDouble();
        } while (p > L);

        return k - 1;
    }
}
