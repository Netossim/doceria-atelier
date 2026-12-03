package br.doceria.dominio;

import java.math.BigDecimal;

public record ItemPedido(Produto produto, int quantidade) {
    public BigDecimal subtotal() {
        return produto.preco().multiply(BigDecimal.valueOf(quantidade));
    }
}
