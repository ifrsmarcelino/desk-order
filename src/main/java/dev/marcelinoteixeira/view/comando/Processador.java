package dev.marcelinoteixeira.view.comando;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Mapeia o número de cada opção de um menu ao comando que a executa
 * e desvia a execução para o comando da opção escolhida.
 */
public class Processador {
    private final Map<Integer, Comando> comandos = new HashMap<>();

    /**
     * Cria um processador sem nenhuma opção registrada.
     */
    public Processador() {}

    /**
     * Associa uma opção a um comando.
     *
     * @param opcao número da opção no menu.
     * @param comando comando executado quando a opção é escolhida.
     */
    public void registrar(int opcao, Comando comando) {
        comandos.put(opcao, Objects.requireNonNull(comando, "O comando não pode ser nulo"));
    }

    /**
     * Executa o comando associado à opção.
     *
     * @param opcao número da opção escolhida.
     * @return {@code true} se havia um comando para a opção; {@code false} se a opção não existe.
     */
    public boolean direcionar(int opcao) {
        Comando comando = comandos.get(opcao);
        if (comando == null) return false;

        comando.executar();
        return true;
    }
}
