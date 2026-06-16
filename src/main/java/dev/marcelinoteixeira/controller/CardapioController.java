package dev.marcelinoteixeira.controller;

import dev.marcelinoteixeira.dao.ItemCardapioDAO;
import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.BebidaRecipiente;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;

import java.util.Map;

public class CardapioController {
    private final ItemCardapioDAO itemCardapioDAO = ItemCardapioDAO.getInstance();

    public int addComida(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Comida item = new Comida(nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas);
        Integer id = itemCardapioDAO.add(item);
        if (id == null) throw new IllegalStateException("Não foi possível salvar a comida");
        return id;
    }

    public int addBebida(String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        Bebida item = new Bebida(nome, precoEmCentavos, volumeEmMl, recipiente);
        Integer id = itemCardapioDAO.add(item);
        if (id == null) throw new IllegalStateException("Não foi possível salvar a bebida");
        return id;
    }

    public boolean atualizarComida(int id, String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Comida item = new Comida(nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas);
        return itemCardapioDAO.update(id, item);
    }

    public boolean atualizarBebida(int id, String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        Bebida item = new Bebida(nome, precoEmCentavos, volumeEmMl, recipiente);
        return itemCardapioDAO.update(id, item);
    }

    public boolean removerItem(int id) {
        return itemCardapioDAO.remove(id);
    }

    public ItemCardapio buscarItem(int id) {
        return itemCardapioDAO.find(id);
    }

    public Map<Integer, ItemCardapio> listarItens() {
        return itemCardapioDAO.listWithIds();
    }

}
