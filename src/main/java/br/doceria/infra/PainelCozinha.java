package br.doceria.infra;

import br.doceria.dominio.*;
import java.util.*;
import java.util.function.Consumer;

/** Mantélém a fila de produção: só pedidos EM_PREPARO aparecem na tela da cozinha. */
public class PainelCozinha implements OuvinteStatus {
    private final Set<String> fila = new LinkedHashSet<>();
    private final Consumer<String> saida;
    public PainelCozinha(Consumer<String> saida) { this.saida = saida; }

    public void aoMudarStatus(Pedido p, StatusPedido anterior) {
        if (p.status() == StatusPedido.EM_PREPARO) fila.add(p.id()); else fila.remove(p.id());
        saida.accept("  [Cozinha] fila de produção: " + fila);
    }
    public Set<String> fila() { return Set.copyOf(fila); }
}
