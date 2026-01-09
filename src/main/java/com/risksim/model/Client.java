package com.risksim.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Client {
    private String id;
    private String name;
    private String email;
    private List<Contract> contracts;

    public Client() {
        this.contracts = new ArrayList<>();
    }

    public Client(String name, String email) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.contracts = new ArrayList<>();
    }

    public void addContract(Contract contract) {
        this.contracts.add(contract);
    }
    
    public void removeContract(Contract contract) {
        this.contracts.remove(contract);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<Contract> getContracts() { return contracts; }
    public void setContracts(List<Contract> contracts) { this.contracts = contracts; }
    
    @Override
    public String toString() {
        return name + " (" + contracts.size() + " contrats)";
    }
}
