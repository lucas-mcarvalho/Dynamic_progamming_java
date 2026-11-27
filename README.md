# Programação Dinâmica: substituição de equipamentos (modelo DPGraphJ)

Implementação em Java do estudo de caso do artigo:

> D. Borrego, I. Barba, C. Del Valle, M. Toro. *DPGraphJ: A Java package for the implementation of dynamic programming algorithms*. SoftwareX 28 (2024) 101948. https://doi.org/10.1016/j.softx.2024.101948

Trabalho da disciplina de Projeto e Análise de Algoritmos (UFT).

## O problema

Uma peça de equipamento com idade inicial `e0` deve ser operada por `n` anos. A cada ano, decide-se entre **manter** a peça (custo de manutenção `c(i)`, se a idade `i` for menor que `m`) ou **substituí-la** (custo `t(0) - t(i) + c(0)`). Ao fim do horizonte, a peça é vendida por `t(idade)`. O objetivo é minimizar o custo total.

## Métodos implementados (`codigo/SubstituicaoEquipamento.java`)

| Método | Ideia | Tempo | Memória |
|---|---|---|---|
| `resolverDP` | Modelo DP do artigo: vértice `(i, j, k)`, horizonte dividido ao meio, top-down com memoização | O(m³ log n) | O(m² log n) |
| `resolverBottomUp` | PD clássica ano a ano | O(mn) | O(m) |
| `forcaBruta` | Enumera as 2ⁿ sequências de decisões (validação) | O(n·2ⁿ) | O(1) |

## Como executar

Requer Java 16 ou superior (usa `record`).

```bash
cd codigo
javac SubstituicaoEquipamento.java
java SubstituicaoEquipamento
```

A execução:
1. valida o modelo DP contra a PD ano a ano e a força bruta em 1755 instâncias aleatórias;
2. resolve o exemplo `e0 = 2, n = 8, m = 3`;
3. mede os tempos para `m ∈ {3, 8, 15}` e `n ∈ {10, …, 10⁶}` e imprime em CSV.

Os resultados obtidos estão em `codigo/saida_execucao.txt` e `codigo/resultados.csv` (Intel Core i5-13420H, OpenJDK 21).
