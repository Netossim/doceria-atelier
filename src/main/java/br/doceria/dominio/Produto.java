package br.doceria.dominio;

import java.math.BigDecimal;

/** Item do cardápio. Produtos "sob encomenda" exigem agendamento com antecedência. */
public record Produto(String nome, BigDecimal preco, boolean sobEncomenda) {}
