package com.risksim.service;

import com.risksim.model.Client;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;

public class DataService {
    private static final String FILE_PATH = "clients_db.json";
    private final StorageManager<Client> storage;

    public DataService() {
        this.storage = new StorageManager<>();
    }

    public void saveClients(List<Client> clients) throws IOException {
        storage.save(clients, FILE_PATH);
    }

    public List<Client> loadClients() {
        try {
            return storage.load(FILE_PATH, new TypeReference<List<Client>>() {});
        } catch (IOException e) {
            System.err.println("Erreur chargement: " + e.getMessage());
            return null;
        }
    }
}
