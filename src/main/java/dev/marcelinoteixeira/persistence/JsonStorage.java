package dev.marcelinoteixeira.persistence;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonStorage {

    private static final ObjectMapper mapper = new ObjectMapper();

    private JsonStorage() {
    }

    public static <T> void save(Path path, T object) {
        try {
            Path pasta = path.getParent();

            if (pasta != null) {
                Files.createDirectories(pasta);
            }

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(path.toFile(), object);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar arquivo JSON: " + path, e);
        }
    }

    public static <T> T load(Path path, TypeReference<T> type, T defaultValue) {
        if (!Files.exists(path)) {
            return defaultValue;
        }

        try {
            return mapper.readValue(path.toFile(), type);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar arquivo JSON: " + path, e);
        }
    }

}