package dev.marcelinoteixeira.repository;

import java.sql.SQLException;

/**
 * Erro ao acessar o banco de dados. Envolve a {@link SQLException} original
 * para que quem usa os repositórios não precise tratar exceções do JDBC.
 */
public class PersistenciaException extends RuntimeException {

    /**
     * Cria a exceção a partir do erro do JDBC.
     *
     * @param mensagem descrição da operação que falhou.
     * @param causa erro original do JDBC.
     */
    public PersistenciaException(String mensagem, SQLException causa) {
        super(mensagem + ": " + causa.getMessage(), causa);
    }
}
