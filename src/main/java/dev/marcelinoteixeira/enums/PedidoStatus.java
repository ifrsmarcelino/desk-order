package dev.marcelinoteixeira.enums;

/**
 * Representa os possíveis estados gerais de um pedido.
 */
public enum PedidoStatus {
    /** Pedido aguardando processamento. */
    AGUARDANDO,
    /** Pedido em processamento. */
    PROCESSANDO,
    /** Pedido encerrado. */
    ENCERRADO,
    /** Pedido cancelado. */
    CANCELADO,
}
