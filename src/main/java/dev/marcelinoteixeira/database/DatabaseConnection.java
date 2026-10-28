package dev.marcelinoteixeira.database;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Define uma forma de obter a conexão JDBC com um banco de dados.
 * As implementações são criadas pela {@link DatabaseConnectionFactory}.
 */
public interface DatabaseConnection {

    /**
     * Retorna a conexão com o banco, abrindo-a na primeira chamada.
     *
     * @return conexão aberta com o banco.
     * @throws ClassNotFoundException se o driver JDBC não estiver no classpath.
     * @throws SQLException se não for possível conectar ao banco.
     */
    Connection conectar() throws ClassNotFoundException, SQLException;
}
