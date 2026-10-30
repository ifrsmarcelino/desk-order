package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.ItemCardapioDTO;
import dev.marcelinoteixeira.dto.NovaBebidaDTO;
import dev.marcelinoteixeira.dto.NovaComidaDTO;
import dev.marcelinoteixeira.enums.BebidaRecipiente;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.util.Optional;

/**
 * Altera os dados de um item do cardápio.
 */
public class AlterarItemCardapioComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AlterarItemCardapioComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê o identificador e os novos dados de um item do cardápio e solicita sua atualização.
     */
    @Override
    public void executar() {
        if (!listarCardapio()) {
            terminal.pausar("Nenhum item cadastrado.");
            return;
        }

        try {
            int id = terminal.lerInteiro("ID do item para alterar: ");
            Optional<ItemCardapioDTO> encontrado = facade.buscarItem(id);

            if (encontrado.isEmpty()) {
                terminal.pausar("Item não encontrado.");
                return;
            }

            String nome = terminal.lerTexto("Novo nome: ");
            int preco = terminal.lerPrecoEmCentavos("Novo preço: ");

            boolean atualizado;
            if (encontrado.get().tipo() == ItemCardapioDTO.Tipo.COMIDA) {
                int serve = terminal.lerInteiro("Serve quantas pessoas: ");
                int peso = terminal.lerInteiro("Peso em gramas: ");
                atualizado = facade.atualizarComida(id, new NovaComidaDTO(nome, preco, serve, peso));
            } else {
                int volume = terminal.lerInteiro("Volume em ml: ");
                BebidaRecipiente recipiente = terminal.escolherEnum(BebidaRecipiente.class, "Recipiente");
                atualizado = facade.atualizarBebida(id, new NovaBebidaDTO(nome, preco, volume, recipiente));
            }

            terminal.pausar(atualizado ? "Item atualizado." : "Não foi possível atualizar o item.");
        } catch (IllegalArgumentException | RegraNegocioException e) {
            terminal.pausar("Erro: " + e.getMessage());
        }
    }
}
