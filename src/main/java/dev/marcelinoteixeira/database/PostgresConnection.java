package dev.marcelinoteixeira.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Conexão com o PostgreSQL. A mesma conexão é reaproveitada enquanto estiver aberta.
 */
public class PostgresConnection implements DatabaseConnection {
    private final ConfiguracaoBanco configuracao;
    private Connection conexao;

    /**
     * Cria a conexão com os dados de acesso informados, sem conectar ainda.
     *
     * @param configuracao URL, usuário e senha do banco.
     */
    public PostgresConnection(ConfiguracaoBanco configuracao) {
        this.configuracao = Objects.requireNonNull(configuracao, "A configuração não pode ser nula");
    }

    @Override
    public Connection conectar() throws ClassNotFoundException, SQLException {
        if (conexao == null || conexao.isClosed()) {
            Class.forName("org.postgresql.Driver");
            conexao = DriverManager.getConnection(configuracao.url(), configuracao.usuario(), configuracao.senha());
        }
        return conexao;
    }
}
