import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class Main {
    static final class Entidade {
        final String url;
        final long visitas;

        Entidade(String url, long visitas) {
            this.url = url;
            this.visitas = visitas;
        }
    }

    static boolean precede(Entidade a, Entidade b) {
        return a.visitas > b.visitas
                || (a.visitas == b.visitas && a.url.compareTo(b.url) < 0);
    }

    static void trocar(Entidade[] dados, int a, int b) {
        Entidade auxiliar = dados[a];
        dados[a] = dados[b];
        dados[b] = auxiliar;
    }

    // Mediana de tres e particao em tres vias para tratar valores repetidos.
    static void quicksort(Entidade[] dados, int inicio, int fim) {
        while (fim - inicio > 1) {
            int meio = inicio + (fim - inicio) / 2;
            int ultimo = fim - 1;
            if (precede(dados[meio], dados[inicio])) trocar(dados, meio, inicio);
            if (precede(dados[ultimo], dados[inicio])) trocar(dados, ultimo, inicio);
            if (precede(dados[ultimo], dados[meio])) trocar(dados, ultimo, meio);
            Entidade pivo = dados[meio];
            int menores = inicio;
            int atual = inicio;
            int maiores = fim;
            while (atual < maiores) {
                if (precede(dados[atual], pivo)) {
                    trocar(dados, menores++, atual++);
                } else if (precede(pivo, dados[atual])) {
                    trocar(dados, atual, --maiores);
                } else {
                    atual++;
                }
            }
            // Recorrer somente na menor particao limita a pilha a O(log n).
            if (menores - inicio < fim - maiores) {
                quicksort(dados, inicio, menores);
                inicio = maiores;
            } else {
                quicksort(dados, maiores, fim);
                fim = menores;
            }
        }
    }

    static final class No {
        final Entidade entidade;
        final int origem;

        No(Entidade entidade, int origem) {
            this.entidade = entidade;
            this.origem = origem;
        }
    }

    static final class HeapMaximo {
        private final No[] dados;
        private int tamanho;

        HeapMaximo(int capacidade) {
            dados = new No[capacidade];
        }

        boolean vazio() {
            return tamanho == 0;
        }

        void inserir(No no) {
            if (tamanho == dados.length) throw new IllegalStateException("Heap cheio.");
            int i = tamanho++;
            while (i > 0) {
                int pai = (i - 1) / 2;
                if (!precede(no.entidade, dados[pai].entidade)) break;
                dados[i] = dados[pai];
                i = pai;
            }
            dados[i] = no;
        }

        No extrair() {
            if (vazio()) throw new IllegalStateException("Heap vazio.");
            No resultado = dados[0];
            No ultimo = dados[--tamanho];
            dados[tamanho] = null;
            if (tamanho == 0) return resultado;
            int i = 0;
            while (i < tamanho / 2) {
                int filho = 2 * i + 1;
                if (filho + 1 < tamanho
                        && precede(dados[filho + 1].entidade, dados[filho].entidade)) {
                    filho++;
                }
                if (!precede(dados[filho].entidade, ultimo.entidade)) break;
                dados[i] = dados[filho];
                i = filho;
            }
            dados[i] = ultimo;
            return resultado;
        }
    }

    static Entidade ler(BufferedReader arquivo) throws IOException {
        String linha = arquivo.readLine();
        if (linha == null) return null;
        int separador = 0;
        while (separador < linha.length()
                && !Character.isWhitespace(linha.charAt(separador))) separador++;
        if (separador == 0 || separador == linha.length()) {
            throw new IOException("Linha invalida: esperado URL e numero de visitas.");
        }
        String numero = linha.substring(separador).trim();
        if (numero.isEmpty()) throw new IOException("Linha sem numero de visitas.");
        for (int i = 0; i < numero.length(); i++) {
            if (numero.charAt(i) < '0' || numero.charAt(i) > '9') {
                throw new IOException("Numero de visitas invalido: " + numero);
            }
        }
        try {
            return new Entidade(linha.substring(0, separador), Long.parseLong(numero));
        } catch (NumberFormatException erro) {
            throw new IOException("Numero de visitas excede o limite de long.", erro);
        }
    }

    static void escrever(BufferedWriter arquivo, Entidade entidade) throws IOException {
        arquivo.write(entidade.url);
        arquivo.write(' ');
        arquivo.write(Long.toString(entidade.visitas));
        arquivo.write('\n');
    }

    static Path fita(Path diretorio, int numero) {
        return diretorio.resolve("fita-" + numero + ".txt");
    }

    static int gerarFitas(Path entrada, Path diretorio, int limite) throws IOException {
        Entidade[] bloco = new Entidade[limite];
        int quantidade = 0;
        try (BufferedReader arquivo = Files.newBufferedReader(entrada, StandardCharsets.UTF_8)) {
            while (true) {
                int usados = 0;
                while (usados < limite) {
                    Entidade entidade = ler(arquivo);
                    if (entidade == null) break;
                    bloco[usados++] = entidade;
                }
                if (usados == 0) break;
                quicksort(bloco, 0, usados);
                try (BufferedWriter saida = Files.newBufferedWriter(
                        fita(diretorio, quantidade), StandardCharsets.UTF_8)) {
                    for (int i = 0; i < usados; i++) {
                        escrever(saida, bloco[i]);
                        bloco[i] = null;
                    }
                }
                quantidade = Math.incrementExact(quantidade);
            }
        }
        return quantidade;
    }

    static final class LeitorFitas implements AutoCloseable {
        private final BufferedReader[] arquivos;

        LeitorFitas(int quantidade) {
            arquivos = new BufferedReader[quantidade];
        }

        void abrir(Path diretorio) throws IOException {
            for (int i = 0; i < arquivos.length; i++) {
                arquivos[i] = Files.newBufferedReader(fita(diretorio, i), StandardCharsets.UTF_8);
            }
        }

        Entidade proxima(int origem) throws IOException {
            return ler(arquivos[origem]);
        }

        @Override
        public void close() throws IOException {
            IOException falha = null;
            for (BufferedReader arquivo : arquivos) {
                if (arquivo == null) continue;
                try {
                    arquivo.close();
                } catch (IOException erro) {
                    if (falha == null) falha = erro;
                    else falha.addSuppressed(erro);
                }
            }
            if (falha != null) throw falha;
        }
    }

    static void intercalar(Path diretorio, int quantidade, Path resultado) throws IOException {
        HeapMaximo heap = new HeapMaximo(quantidade);
        try (LeitorFitas fitas = new LeitorFitas(quantidade);
                BufferedWriter saida = Files.newBufferedWriter(resultado, StandardCharsets.UTF_8)) {
            fitas.abrir(diretorio);
            for (int i = 0; i < quantidade; i++) {
                Entidade entidade = fitas.proxima(i);
                if (entidade != null) heap.inserir(new No(entidade, i));
            }
            while (!heap.vazio()) {
                No no = heap.extrair();
                escrever(saida, no.entidade);
                Entidade seguinte = fitas.proxima(no.origem);
                if (seguinte != null) heap.inserir(new No(seguinte, no.origem));
            }
        }
    }

    static final class Temporarios implements AutoCloseable {
        final Path diretorio;

        Temporarios(Path pasta) throws IOException {
            diretorio = Files.createTempDirectory(pasta, ".ordenacao-");
        }

        @Override
        public void close() throws IOException {
            try (DirectoryStream<Path> arquivos = Files.newDirectoryStream(diretorio)) {
                for (Path arquivo : arquivos) Files.deleteIfExists(arquivo);
            }
            Files.deleteIfExists(diretorio);
        }
    }

    public static void ordenar(Path entrada, Path saida, int limite) throws IOException {
        if (limite <= 0) throw new IllegalArgumentException("NUM_ENTIDADES deve ser positivo.");
        Path destino = saida.toAbsolutePath().normalize();
        try (Temporarios temporarios = new Temporarios(destino.getParent())) {
            int quantidade = gerarFitas(entrada, temporarios.diretorio, limite);
            Path resultado = temporarios.diretorio.resolve("resultado.txt");
            intercalar(temporarios.diretorio, quantidade, resultado);
            // Publicar somente depois de concluir; permite entrada igual a saida.
            Files.move(resultado, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Uso: java Main entrada.txt saida.txt NUM_ENTIDADES");
            System.exit(1);
        }
        try {
            int limite = Integer.parseInt(args[2]);
            ordenar(Paths.get(args[0]), Paths.get(args[1]), limite);
        } catch (IOException | IllegalArgumentException | ArithmeticException erro) {
            System.err.println("Erro: " + erro.getMessage());
            System.exit(1);
        }
    }
}
