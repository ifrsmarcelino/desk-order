package dev.marcelinoteixeira.controller;

import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.BebidaRecipiente;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.repository.ItemCardapioRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller responsável pelas operações relacionadas ao cardápio.
 */
public class CardapioController {
    private final ItemCardapioRepository itemCardapioRepository;

    /**
     * Cria um controller de cardápio que usa o repositório de itens informado.
     *
     * @param itemCardapioRepository repositório dos itens do cardápio.
     */
    public CardapioController(ItemCardapioRepository itemCardapioRepository) {
        this.itemCardapioRepository = Objects.requireNonNull(itemCardapioRepository, "O repositório não pode ser nulo");
    }

    /**
     * Cadastra uma nova comida no cardápio.
     *
     * @param nome nome da comida, que não pode repetir o de outro item do cardápio.
     * @param precoEmCentavos preço da comida em centavos.
     * @param serveQuantasPessoas quantidade de pessoas servidas pela comida.
     * @param pesoEmGramas peso da comida em gramas.
     * @return identificador gerado para a comida cadastrada.
     */
    public int addComida(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Comida item = new Comida(nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas);
        verificarNomeDisponivel(item.getNome(), null);
        return itemCardapioRepository.salvar(item);
    }

    /**
     * Cadastra uma nova bebida no cardápio.
     *
     * @param nome nome da bebida, que não pode repetir o de outro item do cardápio.
     * @param precoEmCentavos preço da bebida em centavos.
     * @param volumeEmMl volume da bebida em mililitros.
     * @param recipiente tipo de recipiente da bebida.
     * @return identificador gerado para a bebida cadastrada.
     */
    public int addBebida(String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        Bebida item = new Bebida(nome, precoEmCentavos, volumeEmMl, recipiente);
        verificarNomeDisponivel(item.getNome(), null);
        return itemCardapioRepository.salvar(item);
    }

    /**
     * Atualiza os dados de uma comida já cadastrada.
     * Os pedidos já feitos continuam com o preço antigo.
     *
     * @param id identificador da comida.
     * @param nome novo nome da comida.
     * @param precoEmCentavos novo preço em centavos.
     * @param serveQuantasPessoas nova quantidade de pessoas servidas.
     * @param pesoEmGramas novo peso em gramas.
     * @return {@code true} se a comida foi atualizada; {@code false} se não existe uma comida com esse id no cardápio.
     */
    public boolean atualizarComida(int id, String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Optional<Comida> encontrada = buscarItem(id)
            .filter(Comida.class::isInstance)
            .map(Comida.class::cast);
        if (encontrada.isEmpty()) return false;

        verificarNomeDisponivel(nome, id);
        Comida comida = encontrada.get();
        comida.setNome(nome);
        comida.setPreco(precoEmCentavos);
        comida.setServeQuantasPessoas(serveQuantasPessoas);
        comida.setPesoEmGramas(pesoEmGramas);
        return itemCardapioRepository.atualizar(comida);
    }

    /**
     * Atualiza os dados de uma bebida já cadastrada.
     * Os pedidos já feitos continuam com o preço antigo.
     *
     * @param id identificador da bebida.
     * @param nome novo nome da bebida.
     * @param precoEmCentavos novo preço em centavos.
     * @param volumeEmMl novo volume em mililitros.
     * @param recipiente novo tipo de recipiente.
     * @return {@code true} se a bebida foi atualizada; {@code false} se não existe uma bebida com esse id no cardápio.
     */
    public boolean atualizarBebida(int id, String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        Optional<Bebida> encontrada = buscarItem(id)
            .filter(Bebida.class::isInstance)
            .map(Bebida.class::cast);
        if (encontrada.isEmpty()) return false;

        verificarNomeDisponivel(nome, id);
        Bebida bebida = encontrada.get();
        bebida.setNome(nome);
        bebida.setPreco(precoEmCentavos);
        bebida.setVolumeEmMl(volumeEmMl);
        bebida.setRecipiente(recipiente);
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
    public Optional<ItemCardapio> buscarItem(int id) {
        return itemCardapioRepository.buscarPorId(id).filter(ItemCardapio::isAtivo);
    }

    /**
     * Lista os itens do cardápio, ordenados pelo identificador.
     *
     * @return lista com os itens do cardápio.
     */
    public List<ItemCardapio> listarItens() {
        return itemCardapioRepository.buscarTodos();
    }

    /**
     * Garante que nenhum outro item do cardápio já use o nome informado.
     *
     * @param nome nome desejado.
     * @param idAtual identificador do item que está sendo alterado, ou {@code null} num cadastro novo.
     */
    private void verificarNomeDisponivel(String nome, Integer idAtual) {
        itemCardapioRepository.buscarPorNome(nome)
            .filter(existente -> !existente.getId().equals(idAtual))
            .ifPresent(existente -> {
                throw new IllegalArgumentException("Já existe um item com o nome " + existente.getNome() + " (ID " + existente.getId() + ")");
            });
    }
}
