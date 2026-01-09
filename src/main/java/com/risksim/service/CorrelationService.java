package com.risksim.service;

import com.risksim.model.RiskScenario;
import java.util.List;

public class CorrelationService {

    /**
     * Calcule la proba ajustée selon ce qui s'est déjà passé.
     * @param target Le risque qu'on regarde
     * @param eventHistory La liste des galères qui sont déjà arrivées
     * @return La nouvelle proba
     */
    public double getAdjustedProbability(RiskScenario target, List<String> eventHistory) {
        double p = target.getProbability();
        String name = target.getName();

        // Règle 1 : Accident Travail -> Ça pète la machine (+30%)
        if (eventHistory.contains("Accident Travail") && "Panne Machine".equals(name)) {
             p += 0.30;
        }

        // Règle 2 : Cyber Attaque -> Machine HS (+20%)
        if (eventHistory.contains("Cyber Attaque") && "Panne Machine".equals(name)) {
             p += 0.20;
        }

        // Règle 3 : Panne Machine -> Gros retard de prod (+40%)
        if (eventHistory.contains("Panne Machine") && "Retard de Production".equals(name)) {
             p += 0.40;
        }

        // Règle 4 : Cyber Attaque -> Retard de prod (x2 direct)
        if (eventHistory.contains("Cyber Attaque") && "Retard de Production".equals(name)) {
             p *= 2.0;
        }
        
        return Math.min(0.99, Math.max(0.0, p));
    }
}
