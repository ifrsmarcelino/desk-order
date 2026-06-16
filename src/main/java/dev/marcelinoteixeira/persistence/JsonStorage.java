package dev.marcelinoteixeira.persistence;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Classe utilitária responsável por salvar e carregar dados em arquivos JSON.
 */
public class JsonStorage {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Impede a criação de instâncias desta classe utilitária.
     */
    private JsonStorage() {}

    /**
     * Salva um objeto em arquivo JSON usando o tipo inferido pelo Jackson.
     *
     * @param path caminho do arquivo JSON.
     * @param object objeto que será salvo.
     * @param <T> tipo do objeto salvo.
     * @return {@code true} se salvou com sucesso; {@code false} em caso de erro.
     */
    public static <T> boolean save(Path path, T object) {
        return save(path, object, null);
    }

    /**
     * Salva um objeto em arquivo JSON usando um tipo explícito.
     *
     * @param path caminho do arquivo JSON.
     * @param object objeto que será salvo.
     * @param type tipo usado para serialização.
     * @param <T> tipo do objeto salvo.
     * @return {@code true} se salvou com sucesso; {@code false} em caso de erro.
     */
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

    /**
     * Carrega um objeto a partir de um arquivo JSON.
     *
     * @param path caminho do arquivo JSON.
     * @param type tipo usado para desserialização.
     * @param defaultValue valor retornado quando o arquivo não existe ou não pode ser carregado.
     * @param <T> tipo do objeto carregado.
     * @return objeto carregado ou o valor padrão informado.
     */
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
