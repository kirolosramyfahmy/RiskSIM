package com.risksim.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    @Test
    void testClientCreation() {
        Client c = new Client("Test Client", "test@test.com");
        assertNotNull(c.getId());
        assertEquals("Test Client", c.getName());
        assertTrue(c.getContracts().isEmpty());
    }

    @Test
    void testAddContract() {
        Client c = new Client("Test", "test");
        Contract contract = new Contract("Auto", 1000, 10);
        
        c.addContract(contract);
        assertEquals(1, c.getContracts().size());
        assertEquals(contract, c.getContracts().get(0));
    }
}
