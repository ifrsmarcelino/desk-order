package dev.marcelinoteixeira.facade;

import dev.marcelinoteixeira.dto.ItemCardapioDTO;
import dev.marcelinoteixeira.dto.NovaBebidaDTO;
import dev.marcelinoteixeira.dto.NovaComidaDTO;
import dev.marcelinoteixeira.dto.NovoPedidoDTO;
import dev.marcelinoteixeira.dto.PedidoDetalheDTO;
import dev.marcelinoteixeira.dto.PedidoResumoDTO;
import dev.marcelinoteixeira.enums.PedidoItemStatus;
import dev.marcelinoteixeira.enums.PedidoStatus;
import dev.marcelinoteixeira.repository.ItemCardapioRepository;
import dev.marcelinoteixeira.repository.PedidoRepository;
import dev.marcelinoteixeira.service.CardapioService;
import dev.marcelinoteixeira.service.FiltroPedido;
import dev.marcelinoteixeira.service.PedidoService;

import java.sql.Connection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Porta de entrada única do sistema para a interface com o usuário.
 * Monta os repositórios e os services e repassa a eles cada operação,
 * recebendo e devolvendo só DTOs. Assim a view não conhece services,
 * repositórios nem entidades.
 */
public class DeskOrderFacade {
    private final CardapioService cardapioService;
    private final PedidoService pedidoService;

    /**
     * Cria a facade e todo o subsistema que ela esconde, usando a conexão informada.
     *
     * @param conexao conexão aberta com o banco, já com as tabelas criadas.
     */
    public DeskOrderFacade(Connection conexao) {
        Objects.requireNonNull(conexao, "A conexão não pode ser nula");
        ItemCardapioRepository itemCardapioRepository = new ItemCardapioRepository(conexao);
        PedidoRepository pedidoRepository = new PedidoRepository(conexao);
        this.cardapioService = new CardapioService(itemCardapioRepository);
        this.pedidoService = new PedidoService(pedidoRepository, itemCardapioRepository);
    }

    /**
     * Cadastra uma nova comida no cardápio.
     *
     * @param dados dados da comida.
     * @return identificador gerado para a comida.
     */
    public int cadastrarComida(NovaComidaDTO dados) {
        return cardapioService.cadastrarComida(dados);
    }

    /**
     * Cadastra uma nova bebida no cardápio.
     *
     * @param dados dados da bebida.
     * @return identificador gerado para a bebida.
     */
    public int cadastrarBebida(NovaBebidaDTO dados) {
        return cardapioService.cadastrarBebida(dados);
    }

    /**
     * Substitui os dados de uma comida do cardápio.
     *
     * @param id identificador da comida.
     * @param dados novos dados da comida.
     * @return {@code true} se a comida foi atualizada; {@code false} se não existe uma comida com esse id no cardápio.
     */
    public boolean atualizarComida(int id, NovaComidaDTO dados) {
        return cardapioService.atualizarComida(id, dados);
    }

    /**
     * Substitui os dados de uma bebida do cardápio.
     *
     * @param id identificador da bebida.
     * @param dados novos dados da bebida.
     * @return {@code true} se a bebida foi atualizada; {@code false} se não existe uma bebida com esse id no cardápio.
     */
    public boolean atualizarBebida(int id, NovaBebidaDTO dados) {
        return cardapioService.atualizarBebida(id, dados);
    }

    /**
     * Remove um item do cardápio.
     *
     * @param id identificador do item.
     * @return {@code true} se o item foi removido; {@code false} se não está no cardápio.
     */
    public boolean removerItem(int id) {
        return cardapioService.removerItem(id);
    }

    /**
     * Busca um item do cardápio.
     *
     * @param id identificador do item.
     * @return item encontrado ou {@link Optional#empty()} se não está no cardápio.
     */
    public Optional<ItemCardapioDTO> buscarItem(int id) {
        return cardapioService.buscarItem(id);
    }

    /**
     * Lista os itens do cardápio.
     *
     * @return itens do cardápio, ordenados pelo identificador.
     */
    public List<ItemCardapioDTO> listarItens() {
        return cardapioService.listarItens();
    }

    /**
     * Abre um novo pedido.
     *
     * @param dados mesa e itens do pedido.
     * @return identificador gerado para o pedido.
     */
    public int abrirPedido(NovoPedidoDTO dados) {
        return pedidoService.abrirPedido(dados);
    }

    /**
     * Adiciona itens do cardápio a um pedido aberto. Ou entram todos os itens, ou nenhum.
     *
     * @param pedidoId identificador do pedido.
     * @param itemIds identificadores dos itens do cardápio.
     * @return {@code true} se os itens foram adicionados; {@code false} se o pedido não existe.
     */
    public boolean adicionarItens(int pedidoId, Integer... itemIds) {
        return pedidoService.adicionarItens(pedidoId, itemIds);
    }

    /**
     * Atualiza o status geral de um pedido.
     *
     * @param pedidoId identificador do pedido.
     * @param status novo status do pedido.
     * @return {@code true} se o status foi atualizado; {@code false} se o pedido não existe.
     */
    public boolean atualizarStatusPedido(int pedidoId, PedidoStatus status) {
        return pedidoService.atualizarStatusPedido(pedidoId, status);
    }

    /**
     * Atualiza o status de um item de um pedido aberto, o que pode fechar o pedido.
     *
     * @param pedidoId identificador do pedido.
     * @param numeroItem posição do item no pedido, começando em 1.
     * @param status novo status do item.
     * @return status do pedido depois da alteração, ou {@link Optional#empty()} se o pedido ou o item não existe.
     */
    public Optional<PedidoStatus> atualizarStatusItem(int pedidoId, int numeroItem, PedidoItemStatus status) {
        return pedidoService.atualizarStatusItem(pedidoId, numeroItem, status);
    }

    /**
     * Remove um pedido.
     *
     * @param pedidoId identificador do pedido.
     * @return {@code true} se o pedido foi removido; {@code false} se não existe.
     */
    public boolean removerPedido(int pedidoId) {
        return pedidoService.removerPedido(pedidoId);
    }

    /**
     * Busca um pedido com todos os itens.
     *
     * @param pedidoId identificador do pedido.
     * @return detalhe do pedido ou {@link Optional#empty()} se não existir.
     */
    public Optional<PedidoDetalheDTO> buscarPedido(int pedidoId) {
        return pedidoService.buscarPedido(pedidoId);
    }

    /**
     * Lista todos os pedidos.
     *
     * @return resumo de cada pedido, ordenado pelo identificador.
     */
    public List<PedidoResumoDTO> listarPedidos() {
        return pedidoService.listarPedidos();
    }

    /**
     * Lista os pedidos de uma mesa.
     *
     * @param numeroMesa número da mesa.
     * @return resumo de cada pedido da mesa.
     */
    public List<PedidoResumoDTO> listarPedidosDaMesa(int numeroMesa) {
        return pedidoService.listarPedidos(FiltroPedido.daMesa(numeroMesa));
    }

    /**
     * Lista os pedidos que estão em algum dos status informados.
     *
     * @param status um ou mais status aceitos.
     * @return resumo de cada pedido nesses status.
     */
    public List<PedidoResumoDTO> listarPedidosComStatus(PedidoStatus... status) {
        return pedidoService.listarPedidos(FiltroPedido.comStatus(status));
    }

    /**
     * Lista os pedidos que ainda não foram encerrados nem cancelados.
     *
     * @return resumo de cada pedido em aberto.
     */
    public List<PedidoResumoDTO> listarPedidosEmAberto() {
        return pedidoService.listarPedidos(FiltroPedido.emAberto());
    }
}
