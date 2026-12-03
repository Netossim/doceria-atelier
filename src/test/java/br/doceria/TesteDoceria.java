package br.doceria;

import br.doceria.aplicacao.PedidoService;
import br.doceria.dominio.*;
import br.doceria.infra.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Testes sem framework: java -cp out br.doceria.TesteDoceria */
public class TesteDoceria {
    static int ok = 0;
    static void verifica(boolean cond, String nome) {
        if (!cond) throw new AssertionError("FALHOU: " + nome);
        ok++;
        System.out.println("  ok - " + nome);
    }

    static <T extends Throwable> boolean lanca(Class<T> tipo, Runnable r) {
        try { r.run(); return false; } catch (Throwable t) { return tipo.isInstance(t); }
    }

    public static void main(String[] args) {
        Produto bolo = new Produto("Bolo", new BigDecimal("100.00"), true);
        Produto doce = new Produto("Brigadeiro", new BigDecimal("10.00"), false);
        PedidoService s = new PedidoService(new RepositorioMemoria(), new PixAdapter(new PixApiLegada()));
        PainelCozinha cozinha = new PainelCozinha(x -> {});
        Auditoria audit = new Auditoria();
        s.adicionarOuvinte(cozinha);
        s.adicionarOuvinte(audit);

        // Builder
        verifica(lanca(IllegalArgumentException.class, () -> new PedidoBuilder().item(doce, 1).build()), "Builder exige cliente");
        verifica(lanca(IllegalArgumentException.class, () -> new PedidoBuilder().cliente("A").build()), "Builder exige itens");
        verifica(lanca(IllegalArgumentException.class, () -> new PedidoBuilder().cliente("A").item(bolo, 1).build()), "Encomenda exige agendamento");
        verifica(lanca(IllegalArgumentException.class, () -> new PedidoBuilder().cliente("A").item(doce, 1).cupom(50).build()), "Cupom limitado a 30%");

        // Strategy
        Pedido retirada = s.registrar(new PedidoBuilder().cliente("A").item(doce, 2).build());
        verifica(retirada.frete().compareTo(BigDecimal.ZERO) == 0, "Strategy: retirada sem frete");
        Pedido padrao = s.registrar(new PedidoBuilder().cliente("B").item(doce, 1).entrega(ModalidadeEntrega.PADRAO, 4).build());
        verifica(padrao.frete().compareTo(new BigDecimal("13.00")) == 0, "Strategy: padrão = 5 + 2*4");
        Pedido expresso = s.registrar(new PedidoBuilder().cliente("C").item(doce, 1).entrega(ModalidadeEntrega.EXPRESSA, 4).build());
        verifica(expresso.frete().compareTo(new BigDecimal("27.00")) == 0, "Strategy: expresso = 15 + 3*4");
        verifica(expresso.total().compareTo(new BigDecimal("37.00")) == 0, "Total = itens + frete");

        // Adapter (limite do legado vira 'false' no domínio)
        Produto caro = new Produto("Buffet", new BigDecimal("2000.00"), false);
        verifica(lanca(IllegalStateException.class, () -> s.registrar(new PedidoBuilder().cliente("D").item(caro, 1).build())), "Adapter traduz código 51 em recusa");

        // Observer + máquina de estados
        s.mudarStatus(retirada.id(), StatusPedido.EM_PREPARO);
        verifica(cozinha.fila().contains(retirada.id()), "Observer: cozinha recebe pedido em preparo");
        s.mudarStatus(retirada.id(), StatusPedido.PRONTO);
        verifica(!cozinha.fila().contains(retirada.id()), "Observer: cozinha remove pedido pronto");
        verifica(lanca(IllegalStateException.class, () -> s.mudarStatus(retirada.id(), StatusPedido.EM_PREPARO)), "Transição inválida bloqueada");
        verifica(audit.registros().stream().anyMatch(r -> r.contains("EM_PREPARO -> PRONTO")), "Observer: auditoria registra transições");

        System.out.println("\n" + ok + " verificações passaram.");
    }
}