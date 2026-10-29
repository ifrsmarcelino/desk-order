package dev.marcelinoteixeira.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Funções de apoio ao JDBC usadas pelos repositórios.
 */
final class Jdbc {

    /**
     * Operação no banco que pode lançar {@link SQLException}.
     *
     * @param <R> tipo do resultado da operação.
     */
    @FunctionalInterface
    interface OperacaoSql<R> {
        /**
         * Executa a operação.
         *
         * @return resultado da operação.
         * @throws SQLException se algum comando falhar.
         */
        R executar() throws SQLException;
    }

    /**
     * Impede a criação de instâncias desta classe utilitária.
     */
    private Jdbc() {}

    /**
     * Executa uma operação numa transação: confirma se tudo der certo ou desfaz se algo falhar.
     *
     * @param conexao conexão com o banco.
     * @param operacao comandos que precisam ser gravados juntos.
     * @param <R> tipo do resultado da operação.
     * @return resultado da operação.
     * @throws SQLException se algum comando falhar.
     */
    static <R> R emTransacao(Connection conexao, OperacaoSql<R> operacao) throws SQLException {
        conexao.setAutoCommit(false);
        try {
            R resultado = operacao.executar();
            conexao.commit();
            return resultado;
        } catch (SQLException | RuntimeException e) {
            conexao.rollback();
            throw e;
        } finally {
            conexao.setAutoCommit(true);
        }
    }

    /**
     * Lê o identificador gerado por um {@code INSERT} preparado com {@code RETURN_GENERATED_KEYS}.
     *
     * @param comando comando já executado.
     * @return identificador gerado.
     * @throws SQLException se o banco não retornar o identificador.
     */
    static int idGerado(PreparedStatement comando) throws SQLException {
        try (ResultSet chaves = comando.getGeneratedKeys()) {
            if (!chaves.next()) throw new SQLException("O banco não retornou o id gerado");
            return chaves.getInt("id");
        }
    }
}
