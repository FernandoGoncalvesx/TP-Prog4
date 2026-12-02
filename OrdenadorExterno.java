import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

// Ordenar-Arquivo: fase 1 gera as fitas ordenadas, fase 2 intercala as fitas.
public class OrdenadorExterno {

    // Maximo de fitas abertas ao mesmo tempo. O sistema operacional limita quantos arquivos
    // um programa pode abrir (em alguns sistemas, 256). Se n/m passar disso, a intercalacao
    // e feita em mais passadas, com o mesmo resultado.
    static final int MAX_FITAS = 200;

    // m = NUM_ENTIDADES; f = numero de fitas (0 = padrao n/m)
    static void ordenar(String entrada, String saida, int m, int f) throws IOException {
        if (m <= 0) throw new IllegalArgumentException("NUM_ENTIDADES deve ser maior que zero.");
        if (f == 1 || f < 0) throw new IllegalArgumentException("NUM_FITAS deve ser pelo menos 2.");
        if (f == 0 || f > MAX_FITAS) f = MAX_FITAS;

        File pasta = Files.createTempDirectory("fitas").toFile();
        try {
            long t0 = System.nanoTime();
            long blocos = gerarFitas(entrada, pasta, m, f);
            long t1 = System.nanoTime();
            Intercalador.intercalar(pasta, blocos, m, f, new File(saida));
            long t2 = System.nanoTime();
            Contadores.msGeracao = (t1 - t0) / 1e6;
            Contadores.msIntercalacao = (t2 - t1) / 1e6;
        } finally {
            for (File arquivo : pasta.listFiles()) arquivo.delete(); // apaga as fitas
            pasta.delete();
        }
    }

    // Fase 1: le blocos de ate m entidades, ordena cada um com o Quicksort e grava em uma fita.
    // O bloco k vai para a fita (k % f). Se ha no maximo f blocos (caso padrao, f = n/m),
    // cada bloco fica sozinho no seu arquivo fita-k.txt. Se ha mais blocos que fitas
    // (desafio), cada fita recebe varios blocos, um depois do outro.
    static long gerarFitas(String entrada, File pasta, int m, int f) throws IOException {
        Entidade[] bloco = new Entidade[Math.min(m, 1024)]; // cresce ate m se precisar
        long blocos = 0;
        try (BufferedReader arquivo = abrirLeitura(new File(entrada))) {
            while (true) {
                // Le ate m entidades
                int usados = 0;
                Entidade e;
                while (usados < m && (e = Entidade.ler(arquivo)) != null) {
                    if (usados == bloco.length) bloco = Arrays.copyOf(bloco, Math.min(2 * bloco.length, m));
                    bloco[usados++] = e;
                }
                if (usados == 0) break; // fim do arquivo

                QuickSort.ordenar(bloco, 0, usados);

                // Grava o bloco ordenado no fim da fita (blocos % f)
                try (BufferedWriter fita = abrirEscrita(fita(pasta, (int) (blocos % f)), true)) {
                    for (int i = 0; i < usados; i++) bloco[i].escrever(fita);
                }
                blocos++;
                Contadores.registros += usados;
            }
        }
        Contadores.blocos = blocos;
        return blocos;
    }

    static File fita(File pasta, int numero) {
        return new File(pasta, "fita-" + numero + ".txt");
    }

    // ISO-8859-1 le cada byte como um caractere: a saida fica com os mesmos bytes da entrada
    // e nenhum arquivo e rejeitado por causa de acentos ou codificacao diferente.
    static BufferedReader abrirLeitura(File arquivo) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.ISO_8859_1));
    }

    static BufferedWriter abrirEscrita(File arquivo, boolean noFinal) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(arquivo, noFinal), StandardCharsets.ISO_8859_1));
    }
}
