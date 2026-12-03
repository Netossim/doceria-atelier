package br.doceria.aplicacao;

import br.doceria.dominio.*;
import java.util.*;

/**
 * Orquestra o caso de uso. Conhece apenas abstrações: CalculoFrete (Strategy),
 * GatewayPagamento (alvo do Adapter) e OuvinteStatus (Observer).
 */
public class PedidoService {
    private final PedidoRepositorio repositorio;
    private final GatewayPagamento pagamento;
    private final Map<ModalidadeEntrega, CalculoFrete> fretes = new EnumMap<>(ModalidadeEntrega.class);
    private final List<OuvinteStatus> ouvintes = new ArrayList<>();

    public PedidoService(PedidoRepositorio repositorio, GatewayPagamento pagamento) {
        this.repositorio = repositorio;
        this.pagamento = pagamento;
        fretes.put(ModalidadeEntrega.RETIRADA, new CalculoFrete.Retirada());
        fretes.put(ModalidadeEntrega.PADRAO, new CalculoFrete.PorDistancia());
        fretes.put(ModalidadeEntrega.EXPRESSA, new CalculoFrete.Expresso());
    }

    public void adicionarOuvinte(OuvinteStatus o) { ouvintes.add(o); }

    public Pedido registrar(Pedido pedido) {
        pedido.definirFrete(fretes.get(pedido.modalidade()).calcular(pedido));
        if (!pagamento.cobrar(pedido.cliente(), pedido.total()))
            throw new IllegalStateException("Pagamento recusado para " + pedido.id());
        repositorio.salvar(pedido);
        notificar(pedido, null);
        return pedido;
    }

    public void mudarStatus(String id, StatusPedido novo) {
        Pedido p = repositorio.buscar(id)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado: " + id));
        StatusPedido anterior = p.status();
        if (!anterior.podeIrPara(novo))
            throw new IllegalStateException("Transição inválida: " + anterior + " -> " + novo);
        p.mudarStatus(novo);
        notificar(p, anterior);
    }

    private void notificar(Pedido p, StatusPedido anterior) {
        for (OuvinteStatus o : ouvintes) o.aoMudarStatus(p, anterior);
    }
}
