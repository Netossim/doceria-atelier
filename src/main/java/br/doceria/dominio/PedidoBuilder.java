package br.doceria.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * PADRÃO CRIACIONAL: Builder.
 * O pedido tem muitos campos opcionais e regras que cruzam campos
 * (bolo sob encomenda exige data com 2+ dias; entrega exige distância).
 * Toda a validação acontece em build(): nunca existe Pedido inválido.
 */
public class PedidoBuilder {
    String cliente;
    final List<ItemPedido> itens = new ArrayList<>();
    String observacao = "";
    ModalidadeEntrega modalidade = ModalidadeEntrega.RETIRADA;
    double distanciaKm = 0;
    int cupomPercentual = 0;
    LocalDate agendadoPara;

    public PedidoBuilder cliente(String c) { this.cliente = c; return this; }
    public PedidoBuilder item(Produto p, int qtd) { itens.add(new ItemPedido(p, qtd)); return this; }
    public PedidoBuilder observacao(String o) { this.observacao = o; return this; }
    public PedidoBuilder agendarPara(LocalDate d) { this.agendadoPara = d; return this; }
    public PedidoBuilder cupom(int percentual) { this.cupomPercentual = percentual; return this; }
    public PedidoBuilder entrega(ModalidadeEntrega m, double km) {
        this.modalidade = m; this.distanciaKm = km; return this;
    }

    public Pedido build() {
        if (cliente == null || cliente.isBlank())
            throw new IllegalArgumentException("Cliente é obrigatório");
        if (itens.isEmpty())
            throw new IllegalArgumentException("Pedido sem itens");
        if (itens.stream().anyMatch(i -> i.quantidade() <= 0))
            throw new IllegalArgumentException("Quantidade deve ser positiva");
        if (cupomPercentual < 0 || cupomPercentual > 30)
            throw new IllegalArgumentException("Cupom deve ficar entre 0% e 30%");
        if (modalidade != ModalidadeEntrega.RETIRADA && distanciaKm <= 0)
            throw new IllegalArgumentException("Entrega exige distância em km");
        boolean encomenda = itens.stream().anyMatch(i -> i.produto().sobEncomenda());
        if (encomenda && (agendadoPara == null || agendadoPara.isBefore(LocalDate.now().plusDays(2))))
            throw new IllegalArgumentException("Itens sob encomenda exigem agendamento com 2+ dias");
        return new Pedido(this);
    }
}
