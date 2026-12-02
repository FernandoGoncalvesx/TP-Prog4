import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

// Ferramenta para a analise experimental da documentacao (nao faz parte da solucao do TP).
// Gera os arquivos de entrada, roda cada caso varias vezes e grava medias em CSV.
//
// Uso: java -cp bin Experimentos [repeticoes]     (padrao: 10)
public class Experimentos {
    static int repeticoes = 10;
    static File pasta = new File("experimentos");

    public static void main(String[] args) throws IOException {
        if (args.length > 0) repeticoes = Integer.parseInt(args[0]);
        new File(pasta, "dados").mkdirs();

        System.out.println("Maquina: " + System.getProperty("os.name") + ", Java " + System.getProperty("java.version")
                + ", " + Runtime.getRuntime().availableProcessors() + " processadores");

        for (int i = 0; i < 5; i++) rodar(gerar(50000, "aleatoria"), 1000, 0); // aquece a JVM

        try (PrintWriter csv = new PrintWriter(new File(pasta, "resultados.csv"))) {
            csv.println("experimento,organizacao,n,m,f,blocos,passadas,ms_geracao,ms_intercalacao,ms_total,"
                    + "comparacoes_quick,movimentacoes_quick,comparacoes_heap,movimentacoes_heap");

            // 1) Tamanho da entrada dobrando, nas tres organizacoes iniciais
            String[] organizacoes = {"aleatoria", "crescente", "decrescente"};
            for (String org : organizacoes)
                for (int n = 2000; n <= 1024000; n *= 2)
                    medir(csv, "tamanho", org, n, 10000, 0);

            // 2) Memoria (m) variando, n fixo
            for (int m = 1000; m <= 200000; m *= 2)
                medir(csv, "memoria", "aleatoria", 200000, m, 0);

            // 3) Numero de fitas (f) variando, n e m fixos (200 blocos)
            int[] fitas = {2, 3, 4, 8, 16, 32, 64, 128, 200};
            for (int f : fitas)
                medir(csv, "fitas", "aleatoria", 200000, 1000, f);
        }
        System.out.println("Resultados em " + new File(pasta, "resultados.csv").getAbsolutePath());
    }

    // Roda o caso 'repeticoes' vezes e grava a media dos tempos.
    static void medir(PrintWriter csv, String experimento, String org, int n, int m, int f) throws IOException {
        String entrada = gerar(n, org);
        double geracao = 0, intercalacao = 0;
        for (int r = 0; r < repeticoes; r++) {
            rodar(entrada, m, f);
            geracao += Contadores.msGeracao;
            intercalacao += Contadores.msIntercalacao;
        }
        geracao /= repeticoes;
        intercalacao /= repeticoes;
        csv.println(experimento + "," + org + "," + n + "," + m + "," + Contadores.fitas + ","
                + Contadores.blocos + "," + Contadores.passadas + ","
                + String.format(java.util.Locale.US, "%.3f,%.3f,%.3f", geracao, intercalacao, geracao + intercalacao) + ","
                + Contadores.comparacoesQuick + "," + Contadores.movimentacoesQuick + ","
                + Contadores.comparacoesHeap + "," + Contadores.movimentacoesHeap);
        csv.flush();
        System.out.printf("%-8s %-11s n=%-8d m=%-7d f=%-4d passadas=%d  %.1f ms%n",
                experimento, org, n, m, Contadores.fitas, Contadores.passadas, geracao + intercalacao);
    }

    static void rodar(String entrada, int m, int f) throws IOException {
        Contadores.zerar();
        File saida = new File(pasta, "dados/saida.txt");
        OrdenadorExterno.ordenar(entrada, saida.getPath(), m, f);
        saida.delete();
    }

    // Gera (uma vez) um arquivo com n entidades. A organizacao se refere as visitas:
    // crescente = inverso da saida, decrescente = ja na ordem da saida.
    static String gerar(int n, String org) throws IOException {
        File arquivo = new File(pasta, "dados/entrada_" + org + "_" + n + ".txt");
        if (arquivo.exists()) return arquivo.getPath();
        Random aleatorio = new Random(n);
        try (PrintWriter saida = new PrintWriter(arquivo)) {
            for (int i = 0; i < n; i++) {
                long visitas = org.equals("crescente") ? i : org.equals("decrescente") ? n - i : aleatorio.nextInt(n);
                saida.print("http://www.site" + aleatorio.nextInt(1000000) + ".com/pagina" + i + ".html " + visitas + "\n");
            }
        }
        return arquivo.getPath();
    }
}
