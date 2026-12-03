package br.doceria.dominio;

import java.math.BigDecimal;

/** Porta de pagamento que o domínio entende. Quem fala com o mundo externo é adaptado a ela. */
public interface GatewayPagamento {
    boolean cobrar(String cliente, BigDecimal valor);
}
