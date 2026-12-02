import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;

// Fase 2: intercala as fitas usando o heap maximo (um candidato por fita).
//
// Caso padrao (cada fita tem 1 bloco): uma unica passada, gravando direto no arquivo de saida.
// Desafio (cada fita tem varios blocos): cada passada junta o 1o bloco de todas as fitas,
// depois o 2o bloco de todas, e assim por diante, gravando os resultados na fita de saida.
// Os blocos da fita de saida (agora f vezes maiores) sao redistribuidos nas fitas de entrada
// e repete-se ate sobrar um bloco so. Numero de passadas = teto(log_f(n/m)).
public class Intercalador {

    static void intercalar(File pasta, long blocos, long tamanhoBloco, int f, File saida) throws IOException {
        if (blocos == 0) { // entrada vazia: saida vazia
            OrdenadorExterno.abrirEscrita(saida, false).close();
            return;
        }
        Contadores.fitas = (int) Math.min(blocos, f);
        File fitaSaida = new File(pasta, "fita-saida.txt");
        while (true) {
            int fitas = (int) Math.min(blocos, f);
            long grupos = (blocos + fitas - 1) / fitas; // quantos blocos esta passada vai gerar
            Contadores.passadas++;
            if (grupos == 1) { // ultima passada: grava direto no arquivo final
                passada(pasta, fitas, blocos, tamanhoBloco, grupos, saida);
                return;
            }
            passada(pasta, fitas, blocos, tamanhoBloco, grupos, fitaSaida);
            blocos = grupos;
            tamanhoBloco = tamanhoBloco * fitas;
            redistribuir(pasta, fitaSaida, blocos, tamanhoBloco, (int) Math.min(blocos, f));
        }
    }

    // Uma passada: para cada grupo, intercala o bloco 'grupo' de cada fita.
    // O bloco 'grupo' da fita i e o bloco numero (grupo * fitas + i) da distribuicao.
    static void passada(File pasta, int fitas, long blocos, long tamanhoBloco, long grupos, File destino)
            throws IOException {
        BufferedReader[] entrada = new BufferedReader[fitas];
        long[] restantes = new long[fitas]; // quanto falta ler do bloco atual de cada fita
        HeapMaximo heap = new HeapMaximo(fitas);
        try (BufferedWriter saida = OrdenadorExterno.abrirEscrita(destino, false)) {
            for (int i = 0; i < fitas; i++) entrada[i] = OrdenadorExterno.abrirLeitura(OrdenadorExterno.fita(pasta, i));

            for (long grupo = 0; grupo < grupos; grupo++) {
                // Coloca no heap a primeira entidade do bloco atual de cada fita
                for (int i = 0; i < fitas; i++) {
                    restantes[i] = (grupo * fitas + i < blocos) ? tamanhoBloco : 0;
                    lerProxima(heap, entrada, restantes, i);
                }
                // Tira a maior, escreve na saida e repoe com a proxima da mesma fita
                while (!heap.vazio()) {
                    HeapMaximo.No maior = heap.extrair();
                    maior.entidade.escrever(saida);
                    lerProxima(heap, entrada, restantes, maior.fita);
                }
            }
        } finally {
            for (BufferedReader r : entrada) if (r != null) r.close();
        }
    }

    // Le a proxima entidade da fita e coloca no heap, se o bloco atual dela ainda nao acabou.
    static void lerProxima(HeapMaximo heap, BufferedReader[] entrada, long[] restantes, int fita) throws IOException {
        if (restantes[fita] == 0) return;
        Entidade e = Entidade.ler(entrada[fita]);
        if (e == null) { // fim da fita (o ultimo bloco pode ser menor)
            restantes[fita] = 0;
            return;
        }
        restantes[fita]--;
        heap.inserir(new HeapMaximo.No(e, fita));
    }

    // Copia os blocos da fita de saida para as fitas de entrada: bloco j vai para a fita (j % fitas).
    static void redistribuir(File pasta, File fitaSaida, long blocos, long tamanhoBloco, int fitas) throws IOException {
        BufferedWriter[] destino = new BufferedWriter[fitas];
        try (BufferedReader origem = OrdenadorExterno.abrirLeitura(fitaSaida)) {
            for (int i = 0; i < fitas; i++) destino[i] = OrdenadorExterno.abrirEscrita(OrdenadorExterno.fita(pasta, i), false);
            for (long j = 0; j < blocos; j++) {
                for (long k = 0; k < tamanhoBloco; k++) {
                    Entidade e = Entidade.ler(origem);
                    if (e == null) break;
                    e.escrever(destino[(int) (j % fitas)]);
                }
            }
        } finally {
            for (BufferedWriter w : destino) if (w != null) w.close();
        }
    }
}
