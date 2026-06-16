package dev.marcelinoteixeira;

import dev.marcelinoteixeira.view.ConsoleMenu;

/**
 * Classe principal da aplicação Desk Order.
 */
public class Main {
    /**
     * Impede a criação de instâncias da classe principal.
     */
    private Main() {}

    /**
     * Ponto de entrada da aplicação. Inicializa o menu de console.
     *
     * @param args argumentos de linha de comando, não utilizados pela aplicação.
     */
    public static void main(String[] args) {
        new ConsoleMenu().executar();
    }
}
