package br.doceria.dominio;

import java.util.List;
import java.util.Optional;

public interface PedidoRepositorio {
    void salvar(Pedido pedido);
    Optional<Pedido> buscar(String id);
    List<Pedido> todos();
}
