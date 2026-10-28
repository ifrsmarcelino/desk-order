package dev.marcelinoteixeira.database;

/**
 * Fábrica que cria a {@link DatabaseConnection} do banco escolhido.
 */
public class DatabaseConnectionFactory {

    /**
     * Impede a criação de instâncias desta fábrica.
     */
    private DatabaseConnectionFactory() {}

    /**
     * Cria a conexão para o banco informado.
     *
     * @param banco banco de dados desejado.
     * @return conexão do banco, ainda não aberta.
     */
    public static DatabaseConnection criarConexao(DatabaseOptions banco) {
        return switch (banco) {
            case POSTGRES -> new PostgresConnection(ConfiguracaoBanco.carregar());
        };
    }
}
