package dev.marcelinoteixeira.database;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Dados de acesso ao banco de dados.
 *
 * @param url URL JDBC do banco.
 * @param usuario usuário do banco.
 * @param senha senha do usuário.
 */
public record ConfiguracaoBanco(String url, String usuario, String senha) {
    private static final String ARQUIVO = "/db.properties";

    /**
     * Lê a configuração do arquivo {@code db.properties} do classpath.
     *
     * @return configuração lida do arquivo.
     */
    public static ConfiguracaoBanco carregar() {
        try (InputStream entrada = ConfiguracaoBanco.class.getResourceAsStream(ARQUIVO)) {
            if (entrada == null) throw new IllegalStateException("Arquivo de configuração não encontrado: " + ARQUIVO);

            Properties propriedades = new Properties();
            propriedades.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
            return new ConfiguracaoBanco(
                    obrigatoria(propriedades, "db.url"),
                    obrigatoria(propriedades, "db.usuario"),
                    obrigatoria(propriedades, "db.senha"));
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler " + ARQUIVO, e);
        }
    }

    /**
     * Retorna o valor de uma propriedade que precisa estar definida.
     *
     * @param propriedades propriedades lidas do arquivo.
     * @param chave nome da propriedade.
     * @return valor da propriedade.
     */
    private static String obrigatoria(Properties propriedades, String chave) {
        String valor = propriedades.getProperty(chave);
        if (valor == null || valor.isBlank()) throw new IllegalStateException("Propriedade não definida em " + ARQUIVO + ": " + chave);
        return valor.trim();
    }
}
