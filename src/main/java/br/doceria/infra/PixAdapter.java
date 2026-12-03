package br.doceria.infra;

import br.doceria.dominio.GatewayPagamento;
import java.math.BigDecimal;

/**
 * PADRÃO ESTRUTURAL: Adapter.
 * Converte a interface do SDK legado (centavos + código numérico)
 * na interface do domínio (BigDecimal + boolean).
 */
public class PixAdapter implements GatewayPagamento {
    private static final String CHAVE_DOCERIA = "pix@doceria-atelier.example";
    private final PixApiLegada api;

    public PixAdapter(PixApiLegada api) { this.api = api; }

    @Override
    public boolean cobrar(String cliente, BigDecimal valor) {
        long centavos = valor.movePointRight(2).longValueExact();
        return api.efetuarPix(CHAVE_DOCERIA, centavos) == 0;
    }
}
