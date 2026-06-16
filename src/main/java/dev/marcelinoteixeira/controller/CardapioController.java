package dev.marcelinoteixeira.controller;

import dev.marcelinoteixeira.dao.ItemCardapioDAO;
import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.BebidaRecipiente;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;

import java.util.Map;

/**
 * Controller responsável pelas operações relacionadas ao cardápio.
 */
public class CardapioController {
    private final ItemCardapioDAO itemCardapioDAO = ItemCardapioDAO.getInstance();

    /**
     * Cria um controller de cardápio usando o DAO compartilhado de itens.
     */
    public CardapioController() {}

    /**
     * Cadastra uma nova comida no cardápio.
     *
     * @param nome nome da comida.
     * @param precoEmCentavos preço da comida em centavos.
     * @param serveQuantasPessoas quantidade de pessoas servidas pela comida.
     * @param pesoEmGramas peso da comida em gramas.
     * @return identificador gerado para a comida cadastrada.
     */
    public int addComida(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Comida item = new Comida(nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas);
        Integer id = itemCardapioDAO.add(item);
        if (id == null) throw new IllegalStateException("Não foi possível salvar a comida");
        return id;
    }

    /**
     * Cadastra uma nova bebida no cardápio.
     *
     * @param nome nome da bebida.
     * @param precoEmCentavos preço da bebida em centavos.
     * @param volumeEmMl volume da bebida em mililitros.
     * @param recipiente tipo de recipiente da bebida.
     * @return identificador gerado para a bebida cadastrada.
     */
    public int addBebida(String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        Bebida item = new Bebida(nome, precoEmCentavos, volumeEmMl, recipiente);
        Integer id = itemCardapioDAO.add(item);
        if (id == null) throw new IllegalStateException("Não foi possível salvar a bebida");
        return id;
    }

    /**
     * Atualiza os dados de uma comida já cadastrada.
     *
     * @param id identificador da comida.
     * @param nome novo nome da comida.
     * @param precoEmCentavos novo preço em centavos.
     * @param serveQuantasPessoas nova quantidade de pessoas servidas.
     * @param pesoEmGramas novo peso em gramas.
     * @return {@code true} se a comida foi atualizada; {@code false} se o item não existe ou não pôde ser salvo.
     */
    public boolean atualizarComida(int id, String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Comida item = new Comida(nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas);
        return itemCardapioDAO.update(id, item);
    }

    /**
     * Atualiza os dados de uma bebida já cadastrada.
     *
     * @param id identificador da bebida.
     * @param nome novo nome da bebida.
     * @param precoEmCentavos novo preço em centavos.
     * @param volumeEmMl novo volume em mililitros.
     * @param recipiente novo tipo de recipiente.
     * @return {@code true} se a bebida foi atualizada; {@code false} se o item não existe ou não pôde ser salvo.
     */
    public boolean atualizarBebida(int id, String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        Bebida item = new Bebida(nome, precoEmCentavos, volumeEmMl, recipiente);
        return itemCardapioDAO.update(id, item);
    }

    /**
     * Remove um item do cardápio pelo identificador.
     *
     * @param id identificador do item.
     * @return {@code true} se o item foi removido; {@code false} se não existe ou não pôde ser salvo.
     */
    public boolean removerItem(int id) {
        return itemCardapioDAO.remove(id);
    }

    /**
     * Busca um item do cardápio pelo identificador.
     *
     * @param id identificador do item.
     * @return item encontrado ou {@code null} se não existir.
     */
    public ItemCardapio buscarItem(int id) {
        return itemCardapioDAO.find(id);
    }

    /**
     * Lista os itens cadastrados no cardápio com seus identificadores.
     *
     * @return mapa em que a chave é o identificador e o valor é o item do cardápio.
     */
    public Map<Integer, ItemCardapio> listarItens() {
        return itemCardapioDAO.listWithIds();
    }

}
