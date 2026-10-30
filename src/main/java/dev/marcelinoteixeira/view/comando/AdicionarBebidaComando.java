package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.NovaBebidaDTO;
import dev.marcelinoteixeira.enums.BebidaRecipiente;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Cadastra uma bebida no cardápio.
 */
public class AdicionarBebidaComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AdicionarBebidaComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê os dados de uma bebida pelo terminal e solicita seu cadastro à facade.
     */
    @Override
    public void executar() {
        try {
            terminal.mostrarCabecalho("Nova Bebida");
            String nome = terminal.lerTexto("Nome: ");
            int preco = terminal.lerPrecoEmCentavos("Preço (ex: 8,50): ");
            int volume = terminal.lerInteiro("Volume em ml: ");
            BebidaRecipiente recipiente = terminal.escolherEnum(BebidaRecipiente.class, "Recipiente");

            int id = facade.cadastrarBebida(new NovaBebidaDTO(nome, preco, volume, recipiente));
            terminal.pausar("Bebida cadastrada com ID " + id + ".");
        } catch (IllegalArgumentException | RegraNegocioException e) {
            terminal.pausar("Erro: " + e.getMessage());
        }
    }
}
