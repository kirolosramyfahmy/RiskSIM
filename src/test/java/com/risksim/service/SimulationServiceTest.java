package com.risksim.service;

import com.risksim.model.Contract;
import com.risksim.model.SimulationResult;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SimulationServiceTest {

    @Test
    void testRunSimulation() {
        SimulationService service = new SimulationService();
        Contract contract = new Contract("Auto", 10000, 100);
        
        List<SimulationResult> results = service.runSimulation(contract);
        
        assertNotNull(results);
        assertFalse(results.isEmpty(), "Auto contract should have risks associated");
        
        for (SimulationResult result : results) {
            assertEquals(contract.getId(), result.getContractId());
            if (result.isOccurred()) {
                assertTrue(result.getFinancialLoss() > 0);
            } else {
                assertEquals(0, result.getFinancialLoss());
            }
        }
    }
}
