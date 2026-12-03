package br.doceria.dominio;

/**
 * PADRÃO COMPORTAMENTAL: Observer (lado "observador").
 * Quem reage a uma mudança de status (cliente, cozinha, auditoria)
 * implementa esta interface sem que o PedidoService conheça nenhum deles.
 */
public interface OuvinteStatus {
    /** @param anterior status anterior, ou null se o pedido acabou de ser criado */
    void aoMudarStatus(Pedido pedido, StatusPedido anterior);
}
