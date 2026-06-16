package dev.marcelinoteixeira;

import dev.marcelinoteixeira.controller.CardapioController;
import dev.marcelinoteixeira.controller.PedidoController;
import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.BebidaRecipiente;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.entities.Pedido;
import dev.marcelinoteixeira.entities.PedidoItem;
import dev.marcelinoteixeira.entities.PedidoItemStatus;
import dev.marcelinoteixeira.entities.PedidoStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final CardapioController cardapioController = new CardapioController();
    private static final PedidoController pedidoController = new PedidoController();

    public static void main(String[] args) {
        int opcao;

        do {
            mostrarCabecalho("Desk Order");
            System.out.println("1. Gerenciar cardápio");
            System.out.println("2. Gerenciar pedidos");
            System.out.println("0. Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> menuCardapio();
                case 2 -> menuPedidos();
                case 0 -> System.out.println("Encerrando o sistema.");
                default -> pausar("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void menuCardapio() {
        int opcao;

        do {
            mostrarCabecalho("Cardápio");
            System.out.println("1. Listar itens");
            System.out.println("2. Adicionar comida");
            System.out.println("3. Adicionar bebida");
            System.out.println("4. Alterar item");
            System.out.println("5. Remover item");
            System.out.println("0. Voltar");
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> listarCardapio(true);
                case 2 -> adicionarComida();
                case 3 -> adicionarBebida();
                case 4 -> alterarItemCardapio();
                case 5 -> removerItemCardapio();
                case 0 -> { }
                default -> pausar("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void menuPedidos() {
        int opcao;

        do {
            mostrarCabecalho("Pedidos");
            System.out.println("1. Listar pedidos");
            System.out.println("2. Ver detalhes de um pedido");
            System.out.println("3. Abrir pedido");
            System.out.println("4. Adicionar item a um pedido");
            System.out.println("5. Alterar status do pedido");
            System.out.println("6. Alterar status de um item");
            System.out.println("7. Remover pedido");
            System.out.println("0. Voltar");
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> listarPedidos(true);
                case 2 -> detalharPedido();
                case 3 -> abrirPedido();
                case 4 -> adicionarItemPedido();
                case 5 -> alterarStatusPedido();
                case 6 -> alterarStatusItemPedido();
                case 7 -> removerPedido();
                case 0 -> { }
                default -> pausar("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void adicionarComida() {
        try {
            mostrarCabecalho("Nova Comida");
            String nome = lerTexto("Nome: ");
            int preco = lerPrecoEmCentavos("Preço (ex: 29,90): ");
            int serve = lerInteiro("Serve quantas pessoas: ");
            int peso = lerInteiro("Peso em gramas: ");

            int id = cardapioController.addComida(nome, preco, serve, peso);
            pausar("Comida cadastrada com ID " + id + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    private static void adicionarBebida() {
        try {
            mostrarCabecalho("Nova Bebida");
            String nome = lerTexto("Nome: ");
            int preco = lerPrecoEmCentavos("Preço (ex: 8,50): ");
            int volume = lerInteiro("Volume em ml: ");
            BebidaRecipiente recipiente = escolherEnum(BebidaRecipiente.class, "Recipiente");

            int id = cardapioController.addBebida(nome, preco, volume, recipiente);
            pausar("Bebida cadastrada com ID " + id + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    private static void alterarItemCardapio() {
        if (!listarCardapio(false)) {
            pausar("Nenhum item cadastrado.");
            return;
        }

        try {
            int id = lerInteiro("ID do item para alterar: ");
            ItemCardapio item = cardapioController.buscarItem(id);

            if (item == null) {
                pausar("Item não encontrado.");
                return;
            }

            String nome = lerTexto("Novo nome: ");
            int preco = lerPrecoEmCentavos("Novo preço: ");

            boolean atualizado;
            if (item instanceof Comida) {
                int serve = lerInteiro("Serve quantas pessoas: ");
                int peso = lerInteiro("Peso em gramas: ");
                atualizado = cardapioController.atualizarComida(id, nome, preco, serve, peso);
            } else {
                int volume = lerInteiro("Volume em ml: ");
                BebidaRecipiente recipiente = escolherEnum(BebidaRecipiente.class, "Recipiente");
                atualizado = cardapioController.atualizarBebida(id, nome, preco, volume, recipiente);
            }

            pausar(atualizado ? "Item atualizado." : "Não foi possível atualizar o item.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    private static void removerItemCardapio() {
        if (!listarCardapio(false)) {
            pausar("Nenhum item cadastrado.");
            return;
        }

        int id = lerInteiro("ID do item para remover: ");
        boolean removido = cardapioController.removerItem(id);
        pausar(removido ? "Item removido." : "Item não encontrado.");
    }

    private static void abrirPedido() {
        if (!listarCardapio(false)) {
            pausar("Cadastre itens no cardápio antes de abrir pedidos.");
            return;
        }

        try {
            int mesa = lerInteiro("Número da mesa: ");
            ArrayList<Integer> itemIds = lerIdsItens();
            int id = pedidoController.abrirPedido(mesa, itemIds);
            pausar("Pedido aberto com ID " + id + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    private static void adicionarItemPedido() {
        if (!listarPedidos(false)) {
            pausar("Nenhum pedido cadastrado.");
            return;
        }

        if (!listarCardapio(false)) {
            pausar("Nenhum item de cardápio cadastrado.");
            return;
        }

        try {
            int pedidoId = lerInteiro("ID do pedido: ");
            int itemId = lerInteiro("ID do item do cardápio: ");
            boolean atualizado = pedidoController.adicionarItem(pedidoId, itemId);
            pausar(atualizado ? "Item adicionado ao pedido." : "Pedido ou item não encontrado.");
        } catch (IllegalArgumentException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    private static void alterarStatusPedido() {
        if (!listarPedidos(false)) {
            pausar("Nenhum pedido cadastrado.");
            return;
        }

        int pedidoId = lerInteiro("ID do pedido: ");
        PedidoStatus status = escolherEnum(PedidoStatus.class, "Novo status do pedido");
        boolean atualizado = pedidoController.atualizarStatusPedido(pedidoId, status);
        pausar(atualizado ? "Status do pedido atualizado." : "Pedido não encontrado.");
    }

    private static void alterarStatusItemPedido() {
        int pedidoId = lerInteiro("ID do pedido: ");
        Pedido pedido = pedidoController.buscarPedido(pedidoId);

        if (pedido == null) {
            pausar("Pedido não encontrado.");
            return;
        }

        imprimirPedido(pedidoId, pedido);
        int itemNumero = lerInteiro("Número do item no pedido: ");
        PedidoItemStatus status = escolherEnum(PedidoItemStatus.class, "Novo status do item");
        boolean atualizado = pedidoController.atualizarStatusItem(pedidoId, itemNumero - 1, status);
        pausar(atualizado ? "Status do item atualizado." : "Item não encontrado no pedido.");
    }

    private static void detalharPedido() {
        int pedidoId = lerInteiro("ID do pedido: ");
        Pedido pedido = pedidoController.buscarPedido(pedidoId);

        if (pedido == null) {
            pausar("Pedido não encontrado.");
            return;
        }

        imprimirPedido(pedidoId, pedido);
        pausar(null);
    }

    private static void removerPedido() {
        if (!listarPedidos(false)) {
            pausar("Nenhum pedido cadastrado.");
            return;
        }

        int id = lerInteiro("ID do pedido para remover: ");
        boolean removido = pedidoController.removerPedido(id);
        pausar(removido ? "Pedido removido." : "Pedido não encontrado.");
    }

    private static boolean listarCardapio(boolean pausarDepois) {
        Map<Integer, ItemCardapio> itens = new TreeMap<>(cardapioController.listarItens());
        mostrarCabecalho("Itens do Cardápio");

        if (itens.isEmpty()) {
            System.out.println("Nenhum item cadastrado.");
            if (pausarDepois) pausar(null);
            return false;
        }

        itens.forEach((id, item) -> System.out.println(formatarItemCardapio(id, item)));
        if (pausarDepois) pausar(null);
        return true;
    }

    private static boolean listarPedidos(boolean pausarDepois) {
        Map<Integer, Pedido> pedidos = new TreeMap<>(pedidoController.listarPedidos());
        mostrarCabecalho("Pedidos");

        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado.");
            if (pausarDepois) pausar(null);
            return false;
        }

        pedidos.forEach((id, pedido) -> {
            int total = calcularTotalPedido(pedido);
            System.out.printf(
                "#%d | Mesa %d | %s | %d item(ns) | Total %s%n",
                id,
                pedido.getNumeroMesa(),
                pedido.getStatus(),
                pedido.getItens().size(),
                formatarPreco(total)
            );
        });

        if (pausarDepois) pausar(null);
        return true;
    }

    private static void imprimirPedido(int id, Pedido pedido) {
        mostrarCabecalho("Pedido #" + id);
        System.out.println("Mesa: " + pedido.getNumeroMesa());
        System.out.println("Status: " + pedido.getStatus());
        System.out.println("Total: " + formatarPreco(calcularTotalPedido(pedido)));
        System.out.println();

        for (int i = 0; i < pedido.getItens().size(); i++) {
            PedidoItem pedidoItem = pedido.getItens().get(i);
            System.out.printf(
                "%d. %s | %s%n",
                i + 1,
                formatarItemCardapioSemId(pedidoItem.getItem()),
                pedidoItem.getStatus()
            );
        }
    }

    private static ArrayList<Integer> lerIdsItens() {
        ArrayList<Integer> ids = new ArrayList<>();
        System.out.println("Informe os IDs dos itens. Digite 0 para finalizar.");

        while (true) {
            int id = lerInteiro("ID do item: ");
            if (id == 0) break;
            ids.add(id);
        }

        return ids;
    }

    private static String formatarItemCardapio(int id, ItemCardapio item) {
        return "#" + id + " | " + formatarItemCardapioSemId(item);
    }

    private static String formatarItemCardapioSemId(ItemCardapio item) {
        if (item instanceof Comida comida) {
            return String.format(
                "Comida | %s | %s | serve %d pessoa(s) | %dg",
                comida.getNome(),
                formatarPreco(comida.getPreco()),
                comida.getServeQuantasPessoas(),
                comida.getPesoEmGramas()
            );
        }

        Bebida bebida = (Bebida) item;
        return String.format(
            "Bebida | %s | %s | %dml | %s",
            bebida.getNome(),
            formatarPreco(bebida.getPreco()),
            bebida.getVolumeEmMl(),
            bebida.getRecipiente()
        );
    }

    private static int calcularTotalPedido(Pedido pedido) {
        return pedido.getItens()
            .stream()
            .map(PedidoItem::getItem)
            .mapToInt(ItemCardapio::getPreco)
            .sum();
    }

    private static <E extends Enum<E>> E escolherEnum(Class<E> enumClass, String titulo) {
        E[] valores = enumClass.getEnumConstants();

        while (true) {
            System.out.println(titulo + ":");
            for (int i = 0; i < valores.length; i++) {
                System.out.printf("%d. %s%n", i + 1, valores[i]);
            }

            int opcao = lerInteiro("Escolha: ");
            if (opcao >= 1 && opcao <= valores.length) {
                return valores[opcao - 1];
            }

            System.out.println("Opção inválida. Tente novamente.");
        }
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                System.out.println();
                return 0;
            }
            String entrada = scanner.nextLine().trim();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Informe um número inteiro válido.");
            }
        }
    }

    private static int lerPrecoEmCentavos(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Entrada encerrada antes de informar o preço");
            }
            String entrada = scanner.nextLine().trim().replace(",", ".");

            try {
                BigDecimal valor = new BigDecimal(entrada);
                if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Informe um valor positivo.");
                    continue;
                }
                return valor.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValueExact();
            } catch (ArithmeticException | NumberFormatException e) {
                System.out.println("Informe um preço válido. Exemplo: 29,90.");
            }
        }
    }

    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Entrada encerrada antes de informar o texto");
            }
            String texto = scanner.nextLine().trim();
            if (!texto.isBlank()) {
                return texto;
            }
            System.out.println("O texto não pode ser vazio.");
        }
    }

    private static String formatarPreco(int centavos) {
        return "R$ " + BigDecimal.valueOf(centavos, 2).toString().replace(".", ",");
    }

    private static void mostrarCabecalho(String titulo) {
        System.out.println();
        System.out.println("=".repeat(50));
        System.out.println(titulo);
        System.out.println("=".repeat(50));
    }

    private static void pausar(String mensagem) {
        if (mensagem != null && !mensagem.isBlank()) {
            System.out.println(mensagem);
        }
        System.out.print("Pressione Enter para continuar...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        } else {
            System.out.println();
        }
    }
}
