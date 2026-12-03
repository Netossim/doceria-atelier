package br.doceria.infra;

import br.doceria.dominio.Pedido;
import br.doceria.dominio.PedidoRepositorio;
import java.util.*;

public class RepositorioMemoria implements PedidoRepositorio {
    private final Map<String, Pedido> dados = new LinkedHashMap<>();
    public void salvar(Pedido p) { dados.put(p.id(), p); }
    public Optional<Pedido> buscar(String id) { return Optional.ofNullable(dados.get(id)); }
    public List<Pedido> todos() { return List.copyOf(dados.values()); }
}
