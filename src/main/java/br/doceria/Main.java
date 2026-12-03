package br.doceria;

import br.doceria.aplicacao.PedidoService;
import br.doceria.dominio.*;
import br.doceria.infra.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Demonstração de ponta a ponta: java -cp out br.doceria.Main */
public class Main {
    public static void main(String[] args) {
        PedidoService servico = new PedidoService(new RepositorioMemoria(), new PixAdapter(new PixApiLegada()));
        servico.adicionarOuvinte(new NotificadorCliente(System.out::println));
        servico.adicionarOuvinte(new PainelCozinha(System.out::println));
        Auditoria auditoria = new Auditoria();
        servico.adicionarOuvinte(auditoria);

        Produto bolo = new Produto("Bolo de pistache 1kg", new BigDecimal("120.00"), true);
        Produto caixa = new Produto("Caixa de brigadeiros (24)", new BigDecimal("48.90"), false);

        System.out.println("1) Builder rejeitando pedido inválido (bolo sem data):");
        try {
            new PedidoBuilder().cliente("Marina").item(bolo, 1).build();
        } catch (IllegalArgumentException e) {
            System.out.println("  Recusado: " + e.getMessage());
        }

        System.out.println("\n2) Pedido válido com entrega expressa (Strategy + Adapter):");
        Pedido pedido = servico.registrar(new PedidoBuilder()
                .cliente("Marina").item(bolo, 1).item(caixa, 2)
                .observacao("Escrever 'Parabéns, Lu'").cupom(10)
                .agendarPara(LocalDate.now().plusDays(3))
                .entrega(ModalidadeEntrega.EXPRESSA, 6.5).build());
        System.out.println("  Subtotal " + pedido.subtotal() + " | desconto " + pedido.desconto()
                + " | frete " + pedido.frete() + " | TOTAL " + pedido.total());

        System.out.println("\n3) Ciclo de vida (Observer):");
        servico.mudarStatus(pedido.id(), StatusPedido.EM_PREPARO);
        servico.mudarStatus(pedido.id(), StatusPedido.PRONTO);
        servico.mudarStatus(pedido.id(), StatusPedido.ENTREGUE);

        System.out.println("\n4) Auditoria registrada:");
        auditoria.registros().forEach(r -> System.out.println("  " + r));
    }
}
