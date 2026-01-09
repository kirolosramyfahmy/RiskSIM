package com.risksim.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class StorageManager<T> {
    private final ObjectMapper mapper;

    public StorageManager() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule()); // Support pour LocalDateTime
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
        // Robustesse : on ignore les propriétés inconnues pour pas que ça plante si le modèle change
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public void save(List<T> data, String filePath) throws IOException {
        mapper.writeValue(new File(filePath), data);
    }

    public List<T> load(String filePath, TypeReference<List<T>> typeRef) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) return Collections.emptyList();
        return mapper.readValue(file, typeRef);
    }
}
