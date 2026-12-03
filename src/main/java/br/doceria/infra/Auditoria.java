package br.doceria.infra;

import br.doceria.dominio.*;
import java.util.*;

public class Auditoria implements OuvinteStatus {
    private final List<String> registros = new ArrayList<>();
    public void aoMudarStatus(Pedido p, StatusPedido anterior) {
        registros.add(p.id() + ": " + (anterior == null ? "-" : anterior) + " -> " + p.status());
    }
    public List<String> registros() { return List.copyOf(registros); }
}
