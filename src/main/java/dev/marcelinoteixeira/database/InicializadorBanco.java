package dev.marcelinoteixeira.database;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Prepara o banco de dados para uso pela aplicação.
 */
public class InicializadorBanco {
    private static final String SCHEMA = "/sql/schema.sql";

    /**
     * Impede a criação de instâncias desta classe utilitária.
     */
    private InicializadorBanco() {}

    /**
     * Cria as tabelas que ainda não existem, executando o {@code schema.sql}.
     * Pode ser chamado a cada início da aplicação, pois o script só usa {@code CREATE TABLE IF NOT EXISTS}.
     *
     * @param conexao conexão aberta com o banco.
     * @throws SQLException se algum comando do script falhar.
     */
    public static void criarTabelas(Connection conexao) throws SQLException {
        try (Statement comando = conexao.createStatement()) {
            comando.execute(lerScript(SCHEMA));
        }
    }

    /**
     * Lê um script SQL do classpath.
     *
     * @param recurso caminho do script no classpath.
     * @return conteúdo do script.
     */
    private static String lerScript(String recurso) {
        try (InputStream entrada = InicializadorBanco.class.getResourceAsStream(recurso)) {
            if (entrada == null) throw new IllegalStateException("Script não encontrado: " + recurso);
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler " + recurso, e);
        }
    }
}
