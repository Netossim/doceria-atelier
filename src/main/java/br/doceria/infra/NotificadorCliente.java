package br.doceria.infra;

import br.doceria.dominio.*;
import java.util.function.Consumer;

public class NotificadorCliente implements OuvinteStatus {
    private final Consumer<String> saida;
    public NotificadorCliente(Consumer<String> saida) { this.saida = saida; }

    public void aoMudarStatus(Pedido p, StatusPedido anterior) {
        String msg = switch (p.status()) {
            case RECEBIDO -> "recebemos seu pedido! Total R$ " + p.total();
            case EM_PREPARO -> "a cozinha começou o seu pedido";
            case PRONTO -> "pedido pronto para " + (p.modalidade() == ModalidadeEntrega.RETIRADA ? "retirada" : "sair para entrega");
            case ENTREGUE -> "pedido entregue, bom apetite!";
            case CANCELADO -> "pedido cancelado";
        };
        saida.accept("  [WhatsApp -> " + p.cliente() + "] " + msg);
    }
}
