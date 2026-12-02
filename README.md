# TP – Ordenação em memória externa

Ordena um arquivo de páginas web (`URL visitas`) em ordem decrescente de visitas
(empate: URL em ordem alfabética), usando memória limitada e fitas em disco.

## Compilar

```
javac -d bin *.java
```

## Executar

```
java -cp bin Main <entrada> <saida> <NUM_ENTIDADES> [NUM_FITAS] [--stats]
```

- `NUM_ENTIDADES`: quantas entidades cabem na memória (m)
- `NUM_FITAS` (opcional, desafio): número de fitas de entrada f, mínimo 2. Padrão: n/m
- `--stats` (opcional): mostra tempo, comparações e movimentações de cada fase

Exemplos:

```
java -cp bin Main entrada.txt saida.txt 6
java -cp bin Main entrada.txt saida.txt 6 2 --stats
```

## Classes

| Classe             | O que faz                                                         |
|--------------------|-------------------------------------------------------------------|
| `Main`             | lê os parâmetros e chama o ordenador                              |
| `OrdenadorExterno` | fase 1: lê blocos de m entidades, ordena e grava nas fitas        |
| `Intercalador`     | fase 2: intercala as fitas com o heap (uma ou mais passadas)      |
| `QuickSort`        | Quicksort feito à mão (pivô pela mediana de três)                 |
| `HeapMaximo`       | heap máximo feito à mão, um candidato por fita                    |
| `Entidade`         | URL + visitas, critério de ordenação, leitura e escrita de linhas |
| `Contadores`       | tempos, comparações e movimentações de cada fase                  |

## Experimentos (para a documentação)

```
javac -d bin *.java experimentos/*.java
java -cp bin Experimentos 10
```

Gera as entradas em `experimentos/dados/` e grava as médias de 10 execuções em
`experimentos/resultados.csv`.
