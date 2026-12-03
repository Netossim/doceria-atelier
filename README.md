# Doceria Atelier — Sistema de Pedidos de Confeitaria

Backend em Java 17+ (sem dependências externas) que registra encomendas de uma confeitaria:
valida o pedido, calcula frete, cobra via Pix e avisa cliente, cozinha e auditoria a cada mudança de status.

## Como executar
```bash
./run.sh      # compila, roda 13 verificações e a demonstração
```

## 1. Problema
Uma confeitaria recebe encomendas com muitas opções (itens, recado no bolo, cupom, retirada ou entrega, data agendada).
Regras reais: bolo **sob encomenda** exige 2+ dias de antecedência; o frete muda por modalidade; o pagamento passa
por um SDK Pix de terceiros que não podemos alterar; e **três** interessados precisam saber quando o status muda.
Isso justifica 4 padrões de 3 categorias, cada um ligado a uma dor concreta.

## 2. Arquitetura (camadas, dependências apontando para o domínio)
| Camada | Conteúdo |
|---|---|
| Apresentação | `Main` (demo de ponta a ponta) |
| Aplicação | `PedidoService` (orquestra o caso de uso) |
| Domínio | `Pedido`, `PedidoBuilder`, `CalculoFrete`, `OuvinteStatus`, `GatewayPagamento`, `PedidoRepositorio` |
| Infraestrutura | `PixAdapter`, `PixApiLegada` (SDK simulado), `RepositorioMemoria`, `NotificadorCliente`, `PainelCozinha`, `Auditoria` |

## 3. Diagrama de classes (Mermaid; renderiza no GitHub e em mermaid.live)
```mermaid
classDiagram
  class PedidoBuilder {<<Builder>> +cliente() +item() +cupom() +agendarPara() +entrega() +build() Pedido}
  class Pedido {-status -frete +total() +mudarStatus()}
  PedidoBuilder ..> Pedido : cria
  class CalculoFrete {<<Strategy>> <<interface>> +calcular(Pedido)}
  CalculoFrete <|.. Retirada
  CalculoFrete <|.. PorDistancia
  CalculoFrete <|.. Expresso
  class OuvinteStatus {<<Observer>> <<interface>> +aoMudarStatus(Pedido, StatusPedido)}
  OuvinteStatus <|.. NotificadorCliente
  OuvinteStatus <|.. PainelCozinha
  OuvinteStatus <|.. Auditoria
  class GatewayPagamento {<<Target>> <<interface>> +cobrar(cliente, valor) boolean}
  class PixAdapter {<<Adapter>> -api}
  class PixApiLegada {<<Adaptee>> +efetuarPix(chave, centavos) int}
  GatewayPagamento <|.. PixAdapter
  PixAdapter --> PixApiLegada : traduz
  class PedidoService {+registrar() +mudarStatus() +adicionarOuvinte()}
  PedidoService --> CalculoFrete
  PedidoService --> GatewayPagamento
  PedidoService o--> OuvinteStatus : notifica
  PedidoService --> PedidoRepositorio
```

## 4. Justificativa técnica por padrão

### Builder (criacional) — `PedidoBuilder`
- **Problema:** pedido com 5+ campos opcionais e regras que cruzam campos (encomenda x data, entrega x distância, cupom até 30%).
- **Por que este:** a validação fica em um único `build()`; o `Pedido` nunca existe inválido e é imutável após criado.
- **Alternativa:** construtor telescópico (6+ parâmetros, vários `null`) ou setters + `validar()` chamado "por convenção".
- **Sem ele:** validação espalhada em controladores/serviços; pedidos incompletos circulando; ordem de parâmetros trocada sem erro de compilação.
- **Manutenção:** novo campo (ex.: alergias) = um método no Builder, sem quebrar chamadas existentes.

### Strategy (comportamental) — `CalculoFrete`
- **Problema:** três regras de preço de frete que mudam por promoção e por zona de entrega.
- **Por que este:** cada regra vira uma classe pequena e testável; `PedidoService` não tem `if/switch` de modalidade.
- **Alternativa:** `switch` em `PedidoService` ou método `calcularFrete()` em `Pedido`.
- **Sem ele:** cada regra nova obriga a editar (e re-testar) o serviço central; risco de regressão nas demais.
- **Manutenção:** nova modalidade (ex.: "Dia seguinte") = nova classe + 1 linha no mapa; princípio aberto/fechado.

### Observer (comportamental) — `OuvinteStatus`
- **Problema:** cliente, cozinha e auditoria precisam reagir ao mesmo evento (mudança de status) de formas diferentes.
- **Por que este:** `PedidoService` apenas notifica; quem escuta é plugado em `adicionarOuvinte`.
- **Alternativa:** chamar `whatsapp.enviar()`, `cozinha.atualizar()`, `log.registrar()` diretamente dentro do serviço.
- **Sem ele:** o serviço dependeria de todos os canais; adicionar e-mail ou SMS exigiria alterar o núcleo e seus testes.
- **Manutenção:** novo canal = nova classe; os testes usam ouvintes falsos, sem rede.

### Adapter (estrutural) — `PixAdapter`
- **Problema:** o SDK Pix fala em centavos (`long`) e códigos numéricos (`0`, `22`, `51`); o domínio fala `BigDecimal` e `boolean`. O SDK não pode ser modificado.
- **Por que este:** a tradução fica em um ponto só; o domínio continua independente do fornecedor.
- **Alternativa:** chamar o SDK direto no serviço, ou editar o SDK (impossível, é de terceiro).
- **Sem ele:** conversão de centavos e interpretação de códigos espalhadas; trocar de fornecedor reescreveria o serviço.
- **Manutenção:** novo fornecedor = novo adapter que implementa `GatewayPagamento`.

## 5. Análise crítica (onde NÃO usei padrão e custos)
- **Singleton:** descartado. O repositório e o gateway são injetados pelo construtor; Singleton esconderia dependências e atrapalharia os testes.
- **Facade:** `PedidoService` não foi declarado como Facade. Ele é só o caso de uso; rotular assim seria forçar padrão.
- **Decorator para extras (cobertura, vela):** descartado. Extras são itens comuns de `ItemPedido`; Decorator seria complexidade sem ganho.
- **Strategy para cupom:** descartado. Hoje é um percentual validado no Builder; se surgirem regras como "leve 3 pague 2", aí sim migrar.
- **Factory para `Produto`:** descartado. `Produto` é um `record` simples, sem hierarquia.
- **Trade-offs:** +9 tipos e mais indireção (para ler o frete é preciso ir ao mapa do serviço e depois à classe); em troca, regras novas entram sem alterar o núcleo.
- **Limitações assumidas:** persistência só em memória; Pix é um SDK simulado; sem API HTTP. Foi uma escolha para manter o foco nos padrões e rodar com apenas o JDK.
- **Observer síncrono:** se um ouvinte lançar exceção, os seguintes não são notificados. Em produção seria preciso isolar falhas ou usar fila.
