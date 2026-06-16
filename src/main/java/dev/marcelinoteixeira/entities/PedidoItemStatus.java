package dev.marcelinoteixeira.entities;

/**
 * Representa os possíveis estados de preparo de um item de pedido.
 */
public enum PedidoItemStatus {
    /** Item aguardando início do preparo. */
    AGUARDANDO,
    /** Item em preparo. */
    EM_PREPARO,
    /** Item com preparo finalizado. */
    FINALIZADO,
    /** Item entregue ao cliente. */
    ENTREGUE,
    /** Item cancelado. */
    CANCELADO,
}
