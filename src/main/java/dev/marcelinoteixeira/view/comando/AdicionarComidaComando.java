package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.NovaComidaDTO;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Cadastra uma comida no cardápio.
 */
public class AdicionarComidaComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AdicionarComidaComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê os dados de uma comida pelo terminal e solicita seu cadastro à facade.
     */
    @Override
    public void executar() {
        try {
            terminal.mostrarCabecalho("Nova Comida");
            String nome = terminal.lerTexto("Nome: ");
            int preco = terminal.lerPrecoEmCentavos("Preço (ex: 29,90): ");
            int serve = terminal.lerInteiro("Serve quantas pessoas: ");
            int peso = terminal.lerInteiro("Peso em gramas: ");

            int id = facade.cadastrarComida(new NovaComidaDTO(nome, preco, serve, peso));
            terminal.pausar("Comida cadastrada com ID " + id + ".");
        } catch (IllegalArgumentException | RegraNegocioException e) {
            terminal.pausar("Erro: " + e.getMessage());
        }
    }
}
