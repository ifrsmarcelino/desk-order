package dev.marcelinoteixeira.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa um pedido feito no restaurante.
 * Pedidos são criados apenas pelo {@link Builder}.
 */
public class Pedido implements Identificavel {
    /** Quantidade máxima de itens em um pedido. */
    public static final int MAX_ITENS = 20;

    private Integer id;
    private int numeroMesa;
    private PedidoStatus status;
    private final LocalDateTime abertoEm;
    private final List<Item> itens = new ArrayList<>();

    /**
     * Cria um pedido com os dados reunidos pelo builder.
     *
     * @param builder builder com os dados do pedido.
     */
    private Pedido(Builder builder) {
        setNumeroMesa(Objects.requireNonNull(builder.numeroMesa, "O número da mesa é obrigatório"));
        setStatus(builder.status);
        this.abertoEm = Objects.requireNonNull(builder.abertoEm, "A data de abertura não pode ser nula");

        if (builder.itens.isEmpty()) throw new IllegalArgumentException("O pedido precisa ter pelo menos um item");
        for (Builder.DadosItem dados : builder.itens) {
            if (dados.id() == null) {
                adicionarItem(dados.itemCardapio());
            } else {
                Item item = new Item(dados.itemCardapio(), dados.precoEmCentavos(), dados.status());
                item.setId(dados.id());
                incluir(item);
            }
        }

        if (builder.id != null) setId(builder.id);
    }

    /**
     * Retorna o identificador do pedido.
     *
     * @return identificador ou {@code null} se o pedido ainda não foi salvo.
     */
    @Override
    public Integer getId() {
        return id;
    }

    /**
     * Define o identificador do pedido. Só pode ser chamado uma vez.
     *
     * @param id identificador gerado, que não pode ser nulo.
     */
    @Override
    public void setId(Integer id) {
        if (this.id != null) throw new IllegalStateException("O id já foi definido e não pode ser alterado");
        this.id = Objects.requireNonNull(id, "O id não pode ser nulo");
    }

    /**
     * Retorna o número da mesa do pedido.
     *
     * @return número da mesa.
     */
    public int getNumeroMesa() {
        return numeroMesa;
    }

    /**
     * Altera o número da mesa do pedido.
     *
     * @param numeroMesa número positivo da mesa.
     */
    public void setNumeroMesa(int numeroMesa) {
        if (numeroMesa <= 0) throw new IllegalArgumentException("O número da mesa deve ser positivo");
        this.numeroMesa = numeroMesa;
    }

    /**
     * Retorna o status geral do pedido.
     *
     * @return status atual do pedido.
     */
    public PedidoStatus getStatus() {
        return status;
    }

    /**
     * Altera o status geral do pedido.
     *
     * @param status novo status, que não pode ser nulo.
     */
    public void setStatus(PedidoStatus status) {
        this.status = Objects.requireNonNull(status, "O status não pode ser nulo");
    }

    /**
     * Retorna a data e a hora em que o pedido foi aberto.
     *
     * @return momento de abertura do pedido.
     */
    public LocalDateTime getAbertoEm() {
        return abertoEm;
    }

    /**
     * Retorna os itens que compõem o pedido.
     *
     * @return lista somente leitura com os itens do pedido.
     */
    public List<Item> getItens() {
        return Collections.unmodifiableList(itens);
    }

    /**
     * Adiciona ao pedido um novo item do cardápio, usando o preço atual do cardápio.
     *
     * @param itemCardapio item do cardápio, que precisa estar ativo.
     * @return item criado no pedido.
     */
    public Item adicionarItem(ItemCardapio itemCardapio) {
        Objects.requireNonNull(itemCardapio, "O item não pode ser nulo");
        if (!itemCardapio.isAtivo()) throw new IllegalArgumentException("O item não está mais no cardápio: " + itemCardapio.getNome());

        Item item = new Item(itemCardapio, itemCardapio.getPreco(), PedidoItemStatus.AGUARDANDO);
        incluir(item);
        return item;
    }

    /**
     * Inclui um item na lista respeitando o limite máximo do pedido.
     *
     * @param item item que será incluído.
     */
    private void incluir(Item item) {
        if (itens.size() >= MAX_ITENS) throw new IllegalArgumentException("O pedido atingiu o limite de itens (" + MAX_ITENS + ")");
        itens.add(item);
    }

    /**
     * Representa um item dentro de um pedido.
     * Por ser uma classe interna (não estática), cada item só existe vinculado a uma
     * instância de {@link Pedido}, que é a única que pode criá-lo.
     */
    public class Item implements Identificavel {
        private Integer id;
        private final ItemCardapio itemCardapio;
        private final int precoEmCentavos;
        private PedidoItemStatus status;

        /**
         * Cria um item do pedido.
         *
         * @param itemCardapio item do cardápio escolhido.
         * @param precoEmCentavos preço cobrado pelo item no momento do pedido.
         * @param status status de preparo do item.
         */
        private Item(ItemCardapio itemCardapio, int precoEmCentavos, PedidoItemStatus status) {
            this.itemCardapio = Objects.requireNonNull(itemCardapio, "O item não pode ser nulo");
            if (precoEmCentavos <= 0) throw new IllegalArgumentException("O preço deve ser positivo");
            this.precoEmCentavos = precoEmCentavos;
            setStatus(status);
        }

        /**
         * Retorna o identificador do item do pedido.
         *
         * @return identificador ou {@code null} se o item ainda não foi salvo.
         */
        @Override
        public Integer getId() {
            return id;
        }

        /**
         * Define o identificador do item do pedido. Só pode ser chamado uma vez.
         *
         * @param id identificador gerado, que não pode ser nulo.
         */
        @Override
        public void setId(Integer id) {
            if (this.id != null) throw new IllegalStateException("O id já foi definido e não pode ser alterado");
            this.id = Objects.requireNonNull(id, "O id não pode ser nulo");
        }

        /**
         * Retorna o item do cardápio associado ao item do pedido.
         *
         * @return item do cardápio.
         */
        public ItemCardapio getItemCardapio() {
            return itemCardapio;
        }

        /**
         * Retorna o preço cobrado pelo item, copiado do cardápio quando o item entrou no pedido.
         *
         * @return preço em centavos.
         */
        public int getPrecoEmCentavos() {
            return precoEmCentavos;
        }

        /**
         * Retorna o status de preparo deste item.
         *
         * @return status atual do item.
         */
        public PedidoItemStatus getStatus() {
            return status;
        }

        /**
         * Altera o status de preparo deste item.
         *
         * @param status novo status do item, que não pode ser nulo.
         */
        public void setStatus(PedidoItemStatus status) {
            this.status = Objects.requireNonNull(status, "O status não pode ser nulo");
        }
    }

    /**
     * Monta instâncias de {@link Pedido} passo a passo.
     * O número da mesa e pelo menos um item são obrigatórios. Quando não informados,
     * o status é {@link PedidoStatus#AGUARDANDO} e a abertura é o momento atual.
     */
    public static class Builder {
        private Integer id;
        private Integer numeroMesa;
        private PedidoStatus status = PedidoStatus.AGUARDANDO;
        private LocalDateTime abertoEm = LocalDateTime.now();
        private final List<DadosItem> itens = new ArrayList<>();

        /**
         * Dados de um item guardados até a criação do pedido, já que um {@link Item}
         * só pode ser criado depois que o pedido existe.
         *
         * @param id identificador do item ou {@code null} se é um item novo.
         * @param itemCardapio item do cardápio.
         * @param precoEmCentavos preço cobrado pelo item.
         * @param status status de preparo do item.
         */
        private record DadosItem(Integer id, ItemCardapio itemCardapio, int precoEmCentavos, PedidoItemStatus status) {}

        /**
         * Cria um builder vazio.
         */
        public Builder() {}

        /**
         * Define o identificador de um pedido já salvo.
         *
         * @param id identificador do pedido.
         * @return este builder.
         */
        public Builder comId(Integer id) {
            this.id = id;
            return this;
        }

        /**
         * Define a mesa do pedido.
         *
         * @param numeroMesa número positivo da mesa.
         * @return este builder.
         */
        public Builder paraMesa(int numeroMesa) {
            this.numeroMesa = numeroMesa;
            return this;
        }

        /**
         * Define o status do pedido.
         *
         * @param status status do pedido.
         * @return este builder.
         */
        public Builder comStatus(PedidoStatus status) {
            this.status = status;
            return this;
        }

        /**
         * Define a data e a hora de abertura do pedido.
         *
         * @param abertoEm momento de abertura.
         * @return este builder.
         */
        public Builder abertoEm(LocalDateTime abertoEm) {
            this.abertoEm = abertoEm;
            return this;
        }

        /**
         * Adiciona um novo item do cardápio ao pedido, com o preço atual do cardápio.
         *
         * @param itemCardapio item do cardápio, que precisa estar ativo.
         * @return este builder.
         */
        public Builder adicionarItem(ItemCardapio itemCardapio) {
            Objects.requireNonNull(itemCardapio, "O item não pode ser nulo");
            itens.add(new DadosItem(null, itemCardapio, itemCardapio.getPreco(), PedidoItemStatus.AGUARDANDO));
            return this;
        }

        /**
         * Adiciona um item já salvo, mantendo o preço e o status gravados.
         *
         * @param id identificador do item do pedido.
         * @param itemCardapio item do cardápio.
         * @param precoEmCentavos preço cobrado pelo item.
         * @param status status de preparo do item.
         * @return este builder.
         */
        public Builder adicionarItem(Integer id, ItemCardapio itemCardapio, int precoEmCentavos, PedidoItemStatus status) {
            itens.add(new DadosItem(Objects.requireNonNull(id, "O id não pode ser nulo"), itemCardapio, precoEmCentavos, status));
            return this;
        }

        /**
         * Cria o pedido validando os dados informados.
         *
         * @return pedido criado.
         */
        public Pedido build() {
            return new Pedido(this);
        }
    }
}
