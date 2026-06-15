package dev.marcelinoteixeira.controller;

import dev.marcelinoteixeira.dao.ItemCardapioDAOBase;
import dev.marcelinoteixeira.entities.Comida;

public class CardapioController {
    private final ItemCardapioDAOBase itemCardapioDAO = ItemCardapioDAOBase.getInstance();

    int addComida(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        Comida item = new Comida(nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas);
        return itemCardapioDAO.add(item);
    }

}
