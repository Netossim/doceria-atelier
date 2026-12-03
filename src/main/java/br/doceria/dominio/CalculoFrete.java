package br.doceria.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PADRÃO COMPORTAMENTAL: Strategy.
 * Cada modalidade de entrega tem uma regra de preço própria e elas mudam
 * com frequência (promoções, novas zonas). Trocar a regra = trocar a estratégia.
 */
public interface CalculoFrete {
    BigDecimal calcular(edido pedido);

    class Retirada implements CalculoFrete {
        public BigDecimal calcular(Pedido p) { return BigDecimal.ZERO; }
    }

    /** R$ 5,00 fixos + R$ 2,00 por km. */
    class PorDistancia implements CalculoFrete {
        public BigDecimal calcular(Pedido p) {
            return BigDecimal.valueOf(5 + 2 * p.distanciaKm()).setScale(2, RoundingMode.HALF_UP);
        }
    }

    /** R$ 15,00 fixos + R$ 3,00 por km. */
    class Expresso implements CalculoFrete {
        public BigDecimal calcular(Pedido p) {
            return BigDecimal.valueOf(15 + 3 * p.distanciaKm()).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
