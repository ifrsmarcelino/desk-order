package dev.marcelinoteixeira.persistence;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonStorage {

    private static final ObjectMapper mapper = new ObjectMapper();

    private JsonStorage() {}

    public static <T> boolean save(Path path, T object) {
        return save(path, object, null);
    }

    public static <T> boolean save(Path path, T object, TypeReference<T> type) {
        try {
            Path pasta = path.getParent();

            if (pasta != null) {
                Files.createDirectories(pasta);
            }

            if (type == null) {
                mapper.writerWithDefaultPrettyPrinter()
                        .writeValue(path.toFile(), object);
            } else {
                mapper.writerFor(type)
                        .withDefaultPrettyPrinter()
                        .writeValue(path.toFile(), object);
            }

            return true;
        } catch (IOException e) {
            System.err.println("Erro ao salvar arquivo JSON " + path + ": " + e.getMessage());
            return false;
        }
    }

    public static <T> T load(Path path, TypeReference<T> type, T defaultValue) {
        if (!Files.exists(path)) {
            return defaultValue;
        }

        try {
            return mapper.readValue(path.toFile(), type);

        } catch (Exception e) {
            System.err.println("Aviso: não foi possível carregar " + path + ": " + e.getMessage());
            System.err.println("Iniciando com dados vazios.");
            return defaultValue;
        }
    }

}
