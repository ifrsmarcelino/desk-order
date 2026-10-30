package dev.marcelinoteixeira.view;

import dev.marcelinoteixeira.dto.ItemCardapioDTO;
import dev.marcelinoteixeira.dto.NovaBebidaDTO;
import dev.marcelinoteixeira.dto.NovaComidaDTO;
import dev.marcelinoteixeira.dto.NovoPedidoDTO;
import dev.marcelinoteixeira.dto.PedidoDetalheDTO;
import dev.marcelinoteixeira.dto.PedidoResumoDTO;
import dev.marcelinoteixeira.entities.BebidaRecipiente;
import dev.marcelinoteixeira.entities.PedidoItemStatus;
import dev.marcelinoteixeira.entities.PedidoStatus;
import dev.marcelinoteixeira.repository.PersistenciaException;
import dev.marcelinoteixeira.service.CardapioService;
import dev.marcelinoteixeira.service.FiltroPedido;
import dev.marcelinoteixeira.service.PedidoService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * View de console responsável pela interação com o usuário.
 */
public class ConsoleMenu {
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Scanner scanner = new Scanner(System.in);
    private final CardapioService cardapioService;
    private final PedidoService pedidoService;

    /**
     * Cria o menu de console com os services necessários para executar as ações.
     *
     * @param cardapioService service das operações do cardápio.
     * @param pedidoService service das operações dos pedidos.
     */
    public ConsoleMenu(CardapioService cardapioService, PedidoService pedidoService) {
        this.cardapioService = cardapioService;
        this.pedidoService = pedidoService;
    }

    /**
     * Executa o menu principal da aplicação até que o usuário escolha sair.
     */
    public void executar() {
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

    /**
     * Exibe o submenu de gerenciamento do cardápio e executa a opção escolhida.
     */
    private void menuCardapio() {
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

            try {
                switch (opcao) {
                    case 1 -> listarCardapio(true);
                    case 2 -> adicionarComida();
                    case 3 -> adicionarBebida();
                    case 4 -> alterarItemCardapio();
                    case 5 -> removerItemCardapio();
                    case 0 -> { }
                    default -> pausar("Opção inválida.");
                }
            } catch (PersistenciaException e) {
                pausar("Erro no banco de dados. " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /**
     * Exibe o submenu de gerenciamento de pedidos e executa a opção escolhida.
     */
    private void menuPedidos() {
        int opcao;

        do {
            mostrarCabecalho("Pedidos");
            System.out.println("1. Listar pedidos");
            System.out.println("2. Ver detalhes de um pedido");
            System.out.println("3. Abrir pedido");
            System.out.println("4. Adicionar itens a um pedido");
            System.out.println("5. Alterar status do pedido");
            System.out.println("6. Alterar status de um item");
            System.out.println("7. Remover pedido");
            System.out.println("8. Filtrar pedidos");
            System.out.println("0. Voltar");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> listarPedidos(true);
                    case 2 -> detalharPedido();
                    case 3 -> abrirPedido();
                    case 4 -> adicionarItensPedido();
                    case 5 -> alterarStatusPedido();
                    case 6 -> alterarStatusItemPedido();
                    case 7 -> removerPedido();
                    case 8 -> filtrarPedidos();
                    case 0 -> { }
                    default -> pausar("Opção inválida.");
                }
            } catch (PersistenciaException e) {
                pausar("Erro no banco de dados. " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /**
     * Lê os dados de uma comida pelo terminal e solicita seu cadastro ao service.
     */
    private void adicionarComida() {
        try {
            mostrarCabecalho("Nova Comida");
            String nome = lerTexto("Nome: ");
            int preco = lerPrecoEmCentavos("Preço (ex: 29,90): ");
            int serve = lerInteiro("Serve quantas pessoas: ");
            int peso = lerInteiro("Peso em gramas: ");

            int id = cardapioService.cadastrarComida(new NovaComidaDTO(nome, preco, serve, peso));
            pausar("Comida cadastrada com ID " + id + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    /**
     * Lê os dados de uma bebida pelo terminal e solicita seu cadastro ao service.
     */
    private void adicionarBebida() {
        try {
            mostrarCabecalho("Nova Bebida");
            String nome = lerTexto("Nome: ");
            int preco = lerPrecoEmCentavos("Preço (ex: 8,50): ");
            int volume = lerInteiro("Volume em ml: ");
            BebidaRecipiente recipiente = escolherEnum(BebidaRecipiente.class, "Recipiente");

            int id = cardapioService.cadastrarBebida(new NovaBebidaDTO(nome, preco, volume, recipiente));
            pausar("Bebida cadastrada com ID " + id + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    /**
     * Lê o identificador e os novos dados de um item do cardápio e solicita sua atualização.
     */
    private void alterarItemCardapio() {
        if (!listarCardapio(false)) {
            pausar("Nenhum item cadastrado.");
            return;
        }

        try {
            int id = lerInteiro("ID do item para alterar: ");
            Optional<ItemCardapioDTO> encontrado = cardapioService.buscarItem(id);

            if (encontrado.isEmpty()) {
                pausar("Item não encontrado.");
                return;
            }

            String nome = lerTexto("Novo nome: ");
            int preco = lerPrecoEmCentavos("Novo preço: ");

            boolean atualizado;
            if (encontrado.get().tipo() == ItemCardapioDTO.Tipo.COMIDA) {
                int serve = lerInteiro("Serve quantas pessoas: ");
                int peso = lerInteiro("Peso em gramas: ");
                atualizado = cardapioService.atualizarComida(id, new NovaComidaDTO(nome, preco, serve, peso));
            } else {
                int volume = lerInteiro("Volume em ml: ");
                BebidaRecipiente recipiente = escolherEnum(BebidaRecipiente.class, "Recipiente");
                atualizado = cardapioService.atualizarBebida(id, new NovaBebidaDTO(nome, preco, volume, recipiente));
            }

            pausar(atualizado ? "Item atualizado." : "Não foi possível atualizar o item.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    /**
     * Lê o identificador de um item do cardápio e solicita sua remoção.
     */
    private void removerItemCardapio() {
        if (!listarCardapio(false)) {
            pausar("Nenhum item cadastrado.");
            return;
        }

        int id = lerInteiro("ID do item para remover: ");
        boolean removido = cardapioService.removerItem(id);
        pausar(removido ? "Item removido." : "Item não encontrado.");
    }

    /**
     * Lê os dados necessários para criar um pedido e solicita sua abertura ao service.
     */
    private void abrirPedido() {
        if (!listarCardapio(false)) {
            pausar("Cadastre itens no cardápio antes de abrir pedidos.");
            return;
        }

        try {
            int mesa = lerInteiro("Número da mesa: ");
            List<Integer> itemIds = lerIdsItens();
            int id = pedidoService.abrirPedido(new NovoPedidoDTO(mesa, itemIds));
            pausar("Pedido aberto com ID " + id + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    /**
     * Lê um pedido e os itens do cardápio que serão adicionados a ele.
     */
    private void adicionarItensPedido() {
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
            List<Integer> itemIds = lerIdsItens();
            boolean atualizado = pedidoService.adicionarItens(pedidoId, itemIds.toArray(Integer[]::new));
            pausar(atualizado ? "Itens adicionados ao pedido." : "Pedido não encontrado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    /**
     * Lê um pedido e um novo status para atualizar o status geral do pedido.
     */
    private void alterarStatusPedido() {
        if (!listarPedidos(false)) {
            pausar("Nenhum pedido cadastrado.");
            return;
        }

        int pedidoId = lerInteiro("ID do pedido: ");
        PedidoStatus status = escolherEnum(PedidoStatus.class, "Novo status do pedido");
        boolean atualizado = pedidoService.atualizarStatusPedido(pedidoId, status);
        pausar(atualizado ? "Status do pedido atualizado." : "Pedido não encontrado.");
    }

    /**
     * Lê um pedido, um item do pedido e um novo status para atualizar o item.
     * Avisa quando a alteração encerra ou cancela o pedido.
     */
    private void alterarStatusItemPedido() {
        int pedidoId = lerInteiro("ID do pedido: ");
        Optional<PedidoDetalheDTO> pedido = pedidoService.buscarPedido(pedidoId);

        if (pedido.isEmpty()) {
            pausar("Pedido não encontrado.");
            return;
        }

        imprimirPedido(pedido.get());
        try {
            int itemNumero = lerInteiro("Número do item no pedido: ");
            PedidoItemStatus status = escolherEnum(PedidoItemStatus.class, "Novo status do item");
            Optional<PedidoStatus> statusPedido = pedidoService.atualizarStatusItem(pedidoId, itemNumero, status);

            if (statusPedido.isEmpty()) {
                pausar("Item não encontrado no pedido.");
            } else if (statusPedido.get() == PedidoStatus.ENCERRADO) {
                pausar("Status do item atualizado. Todos os itens foram entregues ou cancelados, e o pedido foi encerrado.");
            } else if (statusPedido.get() == PedidoStatus.CANCELADO) {
                pausar("Status do item atualizado. Todos os itens foram cancelados, e o pedido foi cancelado.");
            } else {
                pausar("Status do item atualizado.");
            }
        } catch (IllegalStateException e) {
            pausar("Erro: " + e.getMessage());
        }
    }

    /**
     * Lê o identificador de um pedido e imprime seus detalhes.
     */
    private void detalharPedido() {
        int pedidoId = lerInteiro("ID do pedido: ");
        Optional<PedidoDetalheDTO> pedido = pedidoService.buscarPedido(pedidoId);

        if (pedido.isEmpty()) {
            pausar("Pedido não encontrado.");
            return;
        }

        imprimirPedido(pedido.get());
        pausar(null);
    }

    /**
     * Lê o identificador de um pedido e solicita sua remoção.
     */
    private void removerPedido() {
        if (!listarPedidos(false)) {
            pausar("Nenhum pedido cadastrado.");
            return;
        }

        int id = lerInteiro("ID do pedido para remover: ");
        boolean removido = pedidoService.removerPedido(id);
        pausar(removido ? "Pedido removido." : "Pedido não encontrado.");
    }

    /**
     * Lista só os pedidos de uma mesa, de um status ou ainda em aberto.
     */
    private void filtrarPedidos() {
        mostrarCabecalho("Filtrar Pedidos");
        System.out.println("1. Por mesa");
        System.out.println("2. Por status");
        System.out.println("3. Em aberto");
        int opcao = lerInteiro("Escolha: ");

        if (opcao < 1 || opcao > 3) {
            pausar("Opção inválida.");
            return;
        }

        FiltroPedido filtro = switch (opcao) {
            case 1 -> FiltroPedido.daMesa(lerInteiro("Número da mesa: "));
            case 2 -> FiltroPedido.comStatus(escolherEnum(PedidoStatus.class, "Status"));
            default -> FiltroPedido.emAberto();
        };

        mostrarCabecalho("Pedidos Encontrados");
        imprimirResumos(pedidoService.listarPedidos(filtro), "Nenhum pedido encontrado.");
        pausar(null);
    }

    /**
     * Lista os itens do cardápio no terminal.
     *
     * @param pausarDepois indica se o menu deve aguardar Enter após a listagem.
     * @return {@code true} se existem itens cadastrados; {@code false} se a lista está vazia.
     */
    private boolean listarCardapio(boolean pausarDepois) {
        List<ItemCardapioDTO> itens = cardapioService.listarItens();
        mostrarCabecalho("Itens do Cardápio");

        if (itens.isEmpty()) {
            System.out.println("Nenhum item cadastrado.");
            if (pausarDepois) pausar(null);
            return false;
        }

        itens.forEach(item -> System.out.println(formatarItemCardapio(item)));
        if (pausarDepois) pausar(null);
        return true;
    }

    /**
     * Lista os pedidos cadastrados no terminal.
     *
     * @param pausarDepois indica se o menu deve aguardar Enter após a listagem.
     * @return {@code true} se existem pedidos cadastrados; {@code false} se a lista está vazia.
     */
    private boolean listarPedidos(boolean pausarDepois) {
        mostrarCabecalho("Pedidos");
        boolean temPedidos = imprimirResumos(pedidoService.listarPedidos(), "Nenhum pedido cadastrado.");
        if (pausarDepois) pausar(null);
        return temPedidos;
    }

    /**
     * Imprime uma linha com o resumo de cada pedido.
     *
     * @param pedidos pedidos que serão exibidos.
     * @param mensagemVazia mensagem exibida quando a lista está vazia.
     * @return {@code true} se havia algum pedido na lista.
     */
    private boolean imprimirResumos(List<PedidoResumoDTO> pedidos, String mensagemVazia) {
        if (pedidos.isEmpty()) {
            System.out.println(mensagemVazia);
            return false;
        }

        pedidos.forEach(pedido -> System.out.printf(
            "#%d | Mesa %d | %s | %d item(ns) | Total %s%n",
            pedido.id(),
            pedido.numeroMesa(),
            pedido.status(),
            pedido.quantidadeItens(),
            formatarPreco(pedido.totalEmCentavos())
        ));
        return true;
    }

    /**
     * Imprime os dados completos de um pedido.
     *
     * @param pedido pedido que será exibido.
     */
    private void imprimirPedido(PedidoDetalheDTO pedido) {
        mostrarCabecalho("Pedido #" + pedido.id());
        System.out.println("Mesa: " + pedido.numeroMesa());
        System.out.println("Status: " + pedido.status());
        System.out.println("Aberto em: " + pedido.abertoEm().format(FORMATO_DATA_HORA));
        System.out.println("Total: " + formatarPreco(pedido.totalEmCentavos()));
        System.out.println();

        pedido.itens().forEach(item -> System.out.printf(
            "%d. %s | %s | %s%n",
            item.numero(),
            item.nome(),
            formatarPreco(item.precoEmCentavos()),
            item.status()
        ));
    }

    /**
     * Lê os identificadores dos itens do cardápio que serão incluídos em um pedido.
     *
     * @return lista com os identificadores informados pelo usuário.
     */
    private List<Integer> lerIdsItens() {
        List<Integer> ids = new ArrayList<>();
        System.out.println("Informe os IDs dos itens. Digite 0 para finalizar.");

        while (true) {
            int id = lerInteiro("ID do item: ");
            if (id == 0) break;
            ids.add(id);
        }

        return ids;
    }

    /**
     * Formata um item do cardápio incluindo seu identificador.
     *
     * @param item item do cardápio.
     * @return texto formatado para exibição.
     */
    private String formatarItemCardapio(ItemCardapioDTO item) {
        return "#" + item.id() + " | " + formatarItemCardapioSemId(item);
    }

    /**
     * Formata um item do cardápio sem incluir o identificador.
     *
     * @param item item do cardápio.
     * @return texto formatado para exibição.
     */
    private String formatarItemCardapioSemId(ItemCardapioDTO item) {
        return switch (item.tipo()) {
            case COMIDA -> String.format(
                "Comida | %s | %s | serve %d pessoa(s) | %dg",
                item.nome(),
                formatarPreco(item.precoEmCentavos()),
                item.serveQuantasPessoas(),
                item.pesoEmGramas()
            );
            case BEBIDA -> String.format(
                "Bebida | %s | %s | %dml | %s",
                item.nome(),
                formatarPreco(item.precoEmCentavos()),
                item.volumeEmMl(),
                item.recipiente()
            );
        };
    }

    /**
     * Exibe as opções de um enum e lê a opção escolhida pelo usuário.
     *
     * @param enumClass classe do enum exibido.
     * @param titulo texto exibido antes das opções.
     * @param <E> tipo do enum.
     * @return valor do enum escolhido.
     */
    private <E extends Enum<E>> E escolherEnum(Class<E> enumClass, String titulo) {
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

    /**
     * Lê um número inteiro do terminal, repetindo a pergunta até receber valor válido.
     *
     * @param mensagem mensagem exibida ao usuário.
     * @return número inteiro informado ou zero se a entrada for encerrada.
     */
    private int lerInteiro(String mensagem) {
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

    /**
     * Lê um preço do terminal e converte para centavos.
     *
     * @param mensagem mensagem exibida ao usuário.
     * @return preço em centavos.
     */
    private int lerPrecoEmCentavos(String mensagem) {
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

    /**
     * Lê um texto não vazio do terminal.
     *
     * @param mensagem mensagem exibida ao usuário.
     * @return texto informado pelo usuário.
     */
    private String lerTexto(String mensagem) {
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

    /**
     * Formata um valor em centavos para exibição em reais.
     *
     * @param centavos valor em centavos.
     * @return valor formatado em reais.
     */
    private String formatarPreco(int centavos) {
        return "R$ " + BigDecimal.valueOf(centavos, 2).toString().replace(".", ",");
    }

    /**
     * Imprime um cabeçalho visual para separar telas do menu.
     *
     * @param titulo título exibido no cabeçalho.
     */
    private void mostrarCabecalho(String titulo) {
        System.out.println();
        System.out.println("=".repeat(50));
        System.out.println(titulo);
        System.out.println("=".repeat(50));
    }

    /**
     * Exibe uma mensagem opcional e aguarda o usuário pressionar Enter.
     *
     * @param mensagem mensagem exibida antes da pausa ou {@code null} para não exibir mensagem.
     */
    private void pausar(String mensagem) {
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
