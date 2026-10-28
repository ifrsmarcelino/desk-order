package dev.marcelinoteixeira;

import dev.marcelinoteixeira.database.DatabaseConnection;
import dev.marcelinoteixeira.database.DatabaseConnectionFactory;
import dev.marcelinoteixeira.database.DatabaseOptions;
import dev.marcelinoteixeira.database.InicializadorBanco;
import dev.marcelinoteixeira.view.ConsoleMenu;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Classe principal da aplicação Desk Order.
 */
public class Main {
    /**
     * Impede a criação de instâncias da classe principal.
     */
    private Main() {}

    /**
     * Ponto de entrada da aplicação. Conecta ao banco, cria as tabelas que faltam e inicializa o menu de console.
     *
     * @param args argumentos de linha de comando, não utilizados pela aplicação.
     */
    public static void main(String[] args) {
        DatabaseConnection banco = DatabaseConnectionFactory.criarConexao(DatabaseOptions.POSTGRES);

        try (Connection conexao = banco.conectar()) {
            InicializadorBanco.criarTabelas(conexao);
            new ConsoleMenu().executar();
        } catch (ClassNotFoundException e) {
            System.err.println("Driver do PostgreSQL não encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Erro ao preparar o banco de dados: " + e.getMessage());
            System.err.println("Verifique se o banco está no ar (docker compose up -d).");
        }
    }
}
