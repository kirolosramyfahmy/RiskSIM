package com.risksim.service;

import com.risksim.model.Client;
import com.risksim.model.Contract;

import java.util.ArrayList;
import java.util.List;

public class DummyDataGenerator {
    
    public static List<Client> generate() {
        List<Client> clients = new ArrayList<>();

        Client c1 = new Client("Alice Dupont", "alice@example.com");
        c1.addContract(new Contract("Auto", 15000, 50));
        c1.addContract(new Contract("Habitation", 250000, 120));
        clients.add(c1);

        Client c2 = new Client("Bob Martin", "bob@example.com");
        c2.addContract(new Contract("Industrie", 1000000, 5000));
        clients.add(c2);

        Client c3 = new Client("Charlie Tech", "contact@charlie-tech.com");
        c3.addContract(new Contract("Industrie", 5000000, 15000));
        c3.addContract(new Contract("Auto", 30000, 80));
        clients.add(c3);

        return clients;
    }
}
