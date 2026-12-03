package br.doceria.dominio;

public enum StatusPedido {
    RECEBIDO, EM_PREPARO, PRONTO, ENTREGUE, CANCELADO;

    /** Máquina de estados do pedido: transições permitidas. */
    public boolean podeIrPara(StatusPedido novo) {
        return switch (this) {
            case RECEBIDO -> novo == EM_PREPARO || novo == CANCELADO;
            case EM_PREPARO -> novo == PRONTO || novo == CANCELADO;
            case PRONTO -> novo == ENTREGUE;
            default -> false;
        };
    }
}
