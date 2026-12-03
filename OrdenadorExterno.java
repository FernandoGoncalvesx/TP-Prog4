import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

// Ordenar-Arquivo: gera as fitas ordenadas (fase 1) e depois intercala as fitas (fase 2).
public class OrdenadorExterno {

    // Maximo de fitas abertas ao mesmo tempo. O sistema operacional limita quantos arquivos
    // um programa pode abrir; acima disso a intercalacao e feita em mais de uma passada.
    static final int MAX_FITAS = 200;

    // m = NUM_ENTIDADES; f = numero de fitas (0 = padrao n/m)
    static void ordenar(String entrada, String saida, int m, int f) throws IOException {
        if (m <= 0) throw new IllegalArgumentException("NUM_ENTIDADES deve ser maior que zero.");
        if (f == 1 || f < 0) throw new IllegalArgumentException("NUM_FITAS deve ser pelo menos 2.");
        if (f == 0 || f > MAX_FITAS) f = MAX_FITAS;

        File pasta = Files.createTempDirectory("fitas").toFile();
        try {
            // Fase 1
            long t0 = System.nanoTime();
            int fitas = gerarFitas(entrada, pasta, m);
            long t1 = System.nanoTime();

            // Fase 2. As fitas da passada atual vao de fita-inicio ate fita-(fim-1).
            // Enquanto houver mais de f fitas, intercala de f em f, criando fitas novas e maiores.
            Contadores.fitas = Math.min(fitas, f);
            int inicio = 0, fim = fitas;
            while (fim - inicio > f) {
                int novaFita = fim;
                for (int i = inicio; i < fim; i += f) {
                    Intercalador.intercalar(fitas(pasta, i, Math.min(i + f, fim)), fita(pasta, novaFita++));
                }
                inicio = fim;
                fim = novaFita;
                Contadores.passadas++;
            }
            // Ultima passada: no maximo f fitas, gravando direto no arquivo de saida.
            Intercalador.intercalar(fitas(pasta, inicio, fim), new File(saida));
            Contadores.passadas++;
            long t2 = System.nanoTime();

            Contadores.msGeracao = (t1 - t0) / 1e6;
            Contadores.msIntercalacao = (t2 - t1) / 1e6;
        } finally {
            for (File arquivo : pasta.listFiles()) arquivo.delete(); // apaga as fitas
            pasta.delete();
        }
    }

    // Gerar-Fitas-Ordenadas: le ate m entidades, ordena com o Quicksort e grava em fita-n.txt.
    // Repete ate o fim do arquivo. Retorna quantas fitas foram geradas.
    static int gerarFitas(String entrada, File pasta, int m) throws IOException {
        Entidade[] bloco = new Entidade[Math.min(m, 1024)]; // cresce ate m se precisar
        int fitas = 0;
        try (BufferedReader arquivo = new BufferedReader(new FileReader(entrada))) {
            while (true) {
                int usados = 0;
                Entidade e;
                while (usados < m && (e = Entidade.ler(arquivo)) != null) {
                    if (usados == bloco.length) bloco = Arrays.copyOf(bloco, Math.min(2 * bloco.length, m));
                    bloco[usados++] = e;
                }
                if (usados == 0) break; // fim do arquivo

                QuickSort.ordenar(bloco, 0, usados);

                try (BufferedWriter fita = new BufferedWriter(new FileWriter(fita(pasta, fitas)))) {
                    for (int i = 0; i < usados; i++) bloco[i].escrever(fita);
                }
                fitas++;
                Contadores.registros += usados;
            }
        }
        Contadores.blocos = fitas;
        return fitas;
    }

    static File fita(File pasta, int numero) {
        return new File(pasta, "fita-" + numero + ".txt");
    }

    // Vetor com as fitas de numero inicio ate fim-1.
    static File[] fitas(File pasta, int inicio, int fim) {
        File[] fitas = new File[fim - inicio];
        for (int i = 0; i < fitas.length; i++) fitas[i] = fita(pasta, inicio + i);
        return fitas;
    }
}
