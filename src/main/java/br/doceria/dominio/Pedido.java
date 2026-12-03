package br.doceria.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** Pedido imutável, exceto status e frete. Só nasce via {@link PedidoBuilder}. */
public class Pedido {
    private static final AtomicLong SEQ = new AtomicLong(1000);

    private final String id = "P" + SEQ.incrementAndGet();
    private final String cliente;
    private final List<ItemPedido> itens;
    private final String observacao;
    private final ModalidadeEntrega modalidade;
    private final double distanciaKm;
    private final int cupomPercentual;
    private final LocalDate agendadoPara;
    private StatusPedido status = StatusPedido.RECEBIDO;
    private BigDecimal frete = BigDecimal.ZERO;

    Pedido(PedidoBuilder b) {
        this.cliente = b.cliente;
        this.itens = List.copyOf(b.itens);
        this.observacao = b.observacao;
        this.modalidade = b.modalidade;
        this.distanciaKm = b.distanciaKm;
        this.cupomPercentual = b.cupomPercentual;
        this.agendadoPara = b.agendadoPara;
    }

    public BigDecimal subtotal() {
        return itens.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal desconto() {
        return subtotal().multiply(BigDecimal.valueOf(cupomPercentual))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal total() {
        return subtotal().subtract(desconto()).add(frete).setScale(2, RoundingMode.HALF_UP);
    }

    public void definirFrete(BigDecimal frete) { this.frete = frete; }
    public void mudarStatus(StatusPedido novo) { this.status = novo; }

    public String id() { return id; }
    public String cliente() { return cliente; }
    public List<ItemPedido> itens() { return itens; }
    public String observacao() { return observacao; }
    public ModalidadeEntrega modalidade() { return modalidade; }
    public double distanciaKm() { return distanciaKm; }
    public LocalDate agendadoPara() { return agendadoPara; }
    public StatusPedido status() { return status; }
    public BigDecimal frete() { return frete; }

    @Override public String toString() {
        return id + " [" + cliente + " | " + status + " | total R$ " + total() + "]";
    }
}
