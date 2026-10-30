package dev.marcelinoteixeira.service;

import dev.marcelinoteixeira.dto.ItemCardapioDTO;
import dev.marcelinoteixeira.dto.NovaBebidaDTO;
import dev.marcelinoteixeira.dto.NovaComidaDTO;
import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.repository.ItemCardapioRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service com as operações do cardápio.
 * Recebe e devolve DTOs, convertendo entre eles e as entidades.
 */
public class CardapioService {
    private final ItemCardapioRepository itemCardapioRepository;

    /**
     * Cria o service do cardápio que usa o repositório de itens informado.
     *
     * @param itemCardapioRepository repositório dos itens do cardápio.
     */
    public CardapioService(ItemCardapioRepository itemCardapioRepository) {
        this.itemCardapioRepository = Objects.requireNonNull(itemCardapioRepository, "O repositório não pode ser nulo");
    }

    /**
     * Cadastra uma nova comida no cardápio.
     *
     * @param dados dados da comida, cujo nome não pode repetir o de outro item do cardápio.
     * @return identificador gerado para a comida cadastrada.
     */
    public int cadastrarComida(NovaComidaDTO dados) {
        Comida comida = new Comida(dados.nome(), dados.precoEmCentavos(), dados.serveQuantasPessoas(), dados.pesoEmGramas());
        verificarNomeDisponivel(comida.getNome(), null);
        return itemCardapioRepository.salvar(comida);
    }

    /**
     * Cadastra uma nova bebida no cardápio.
     *
     * @param dados dados da bebida, cujo nome não pode repetir o de outro item do cardápio.
     * @return identificador gerado para a bebida cadastrada.
     */
    public int cadastrarBebida(NovaBebidaDTO dados) {
        Bebida bebida = new Bebida(dados.nome(), dados.precoEmCentavos(), dados.volumeEmMl(), dados.recipiente());
        verificarNomeDisponivel(bebida.getNome(), null);
        return itemCardapioRepository.salvar(bebida);
    }

    /**
     * Substitui os dados de uma comida já cadastrada.
     * Os pedidos já feitos continuam com o preço antigo.
     *
     * @param id identificador da comida.
     * @param dados novos dados da comida.
     * @return {@code true} se a comida foi atualizada; {@code false} se não existe uma comida com esse id no cardápio.
     */
    public boolean atualizarComida(int id, NovaComidaDTO dados) {
        Optional<Comida> encontrada = buscarAtivo(id, Comida.class);
        if (encontrada.isEmpty()) return false;

        verificarNomeDisponivel(dados.nome(), id);
        Comida comida = encontrada.get();
        comida.setNome(dados.nome());
        comida.setPreco(dados.precoEmCentavos());
        comida.setServeQuantasPessoas(dados.serveQuantasPessoas());
        comida.setPesoEmGramas(dados.pesoEmGramas());
        return itemCardapioRepository.atualizar(comida);
    }

    /**
     * Substitui os dados de uma bebida já cadastrada.
     * Os pedidos já feitos continuam com o preço antigo.
     *
     * @param id identificador da bebida.
     * @param dados novos dados da bebida.
     * @return {@code true} se a bebida foi atualizada; {@code false} se não existe uma bebida com esse id no cardápio.
     */
    public boolean atualizarBebida(int id, NovaBebidaDTO dados) {
        Optional<Bebida> encontrada = buscarAtivo(id, Bebida.class);
        if (encontrada.isEmpty()) return false;

        verificarNomeDisponivel(dados.nome(), id);
        Bebida bebida = encontrada.get();
        bebida.setNome(dados.nome());
        bebida.setPreco(dados.precoEmCentavos());
        bebida.setVolumeEmMl(dados.volumeEmMl());
        bebida.setRecipiente(dados.recipiente());
        return itemCardapioRepository.atualizar(bebida);
    }

    /**
     * Remove um item do cardápio pelo identificador.
     * O item deixa de aparecer no cardápio, mas continua nos pedidos que já o usam.
     *
     * @param id identificador do item.
     * @return {@code true} se o item foi removido; {@code false} se não está no cardápio.
     */
    public boolean removerItem(int id) {
        return itemCardapioRepository.remover(id);
    }

    /**
     * Busca um item do cardápio pelo identificador, desconsiderando os itens removidos.
     *
     * @param id identificador do item.
     * @return item encontrado ou {@link Optional#empty()} se não está no cardápio.
     */
    public Optional<ItemCardapioDTO> buscarItem(int id) {
        return buscarAtivo(id, ItemCardapio.class).map(CardapioService::paraDTO);
    }

    /**
     * Lista os itens do cardápio, ordenados pelo identificador.
     *
     * @return lista com os itens do cardápio.
     */
    public List<ItemCardapioDTO> listarItens() {
        return itemCardapioRepository.buscarTodos()
            .stream()
            .map(CardapioService::paraDTO)
            .toList();
    }

    /**
     * Busca um item que está no cardápio e é do tipo informado.
     *
     * @param id identificador do item.
     * @param tipo classe esperada do item.
     * @param <T> tipo do item.
     * @return item encontrado ou {@link Optional#empty()} se não existe, foi removido ou é de outro tipo.
     */
    private <T extends ItemCardapio> Optional<T> buscarAtivo(int id, Class<T> tipo) {
        return itemCardapioRepository.buscarPorId(id)
            .filter(ItemCardapio::isAtivo)
            .filter(tipo::isInstance)
            .map(tipo::cast);
    }

    /**
     * Garante que nenhum outro item do cardápio já use o nome informado.
     *
     * @param nome nome desejado.
     * @param idAtual identificador do item que está sendo alterado, ou {@code null} num cadastro novo.
     * @throws RegraNegocioException se outro item já usa o nome.
     */
    private void verificarNomeDisponivel(String nome, Integer idAtual) {
        itemCardapioRepository.buscarPorNome(nome)
            .filter(existente -> !existente.getId().equals(idAtual))
            .ifPresent(existente -> {
                throw new RegraNegocioException("Já existe um item com o nome " + existente.getNome() + " (ID " + existente.getId() + ")");
            });
    }

    /**
     * Converte um item do cardápio no DTO de exibição.
     *
     * @param item comida ou bebida.
     * @return DTO com os dados do item.
     */
    private static ItemCardapioDTO paraDTO(ItemCardapio item) {
        return switch (item) {
            case Comida comida -> ItemCardapioDTO.comida(comida.getId(), comida.getNome(), comida.getPreco(),
                    comida.getServeQuantasPessoas(), comida.getPesoEmGramas());
            case Bebida bebida -> ItemCardapioDTO.bebida(bebida.getId(), bebida.getNome(), bebida.getPreco(),
                    bebida.getVolumeEmMl(), bebida.getRecipiente());
            default -> throw new IllegalArgumentException("Tipo de item não suportado: " + item.getClass().getSimpleName());
        };
    }
}
