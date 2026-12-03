package br.doceria.infra;

/**
 * Simula o SDK de um fornecedor externo que NÃO controlamos:
 * recebe centavos (long) e devolve códigos numéricos. Não deve ser alterado.
 */
public class PixApiLegada {
    public int efetuarPix(String chaveRecebedor, long centavos) {
        if (centavos <= 0) return 22;          // valor inválido
        if (centavos > 1_000_00L) return 51; // acima do limite de R$ 1.000 por cobrança
        return 0;                              // sucesso
    }
}
