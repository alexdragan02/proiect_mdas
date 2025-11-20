package com.example.backendmdas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileStorageService {

    @Value("${storage.location:./data}")
    private String storageLocation;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void init() {
        try {
            Path path = Paths.get(storageLocation);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Nu s-a putut crea directorul de stocare!", e);
        }
    }

    public <T> List<T> loadFromFile(String fileName, TypeReference<List<T>> typeReference) {
        init();
        File file = new File(storageLocation + "/" + fileName);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(file, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Eroare la citirea fișierului: " + fileName, e);
        }
    }

    public <T> void saveToFile(String fileName, List<T> data) {
        init();
        File file = new File(storageLocation + "/" + fileName);

        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
        } catch (IOException e) {
            throw new RuntimeException("Eroare la salvarea în fișier: " + fileName, e);
        }
    }

    public <T> T findById(List<T> items, Long id, IdExtractor<T> idExtractor) {
        return items.stream()
                .filter(item -> idExtractor.getId(item).equals(id))
                .findFirst()
                .orElse(null);
    }

    public <T> Long getNextId(List<T> items, IdExtractor<T> idExtractor) {
        return items.stream()
                .map(idExtractor::getId)
                .max(Long::compareTo)
                .orElse(0L) + 1;
    }

    @FunctionalInterface
    public interface IdExtractor<T> {
        Long getId(T item);
    }
}