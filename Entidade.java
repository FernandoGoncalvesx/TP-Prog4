import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

// Uma pagina web (URL) e o numero de visitas que ela recebeu.
public class Entidade {
    String url;
    long visitas;

    Entidade(String url, long visitas) {
        this.url = url;
        this.visitas = visitas;
    }

    // Criterio de ordenacao: mais visitas primeiro; no empate, URL em ordem alfabetica.
    // Retorna true se 'a' deve vir antes de 'b' na saida.
    static boolean precede(Entidade a, Entidade b) {
        return a.visitas > b.visitas
                || (a.visitas == b.visitas && a.url.compareTo(b.url) < 0);
    }

    // Le a proxima entidade do arquivo. Pula linhas em branco. Retorna null no fim do arquivo.
    static Entidade ler(BufferedReader arquivo) throws IOException {
        String linha;
        while ((linha = arquivo.readLine()) != null) {
            linha = linha.replace("\uFEFF", "").replace("\u00EF\u00BB\u00BF", "").trim(); // tira BOM e espacos
            if (linha.isEmpty()) continue;
            String[] partes = linha.split("\\s+"); // "URL visitas"
            return new Entidade(partes[0], Long.parseLong(partes[partes.length - 1]));
        }
        return null;
    }

    // Escreve no formato da entrada: "URL visitas\n".
    void escrever(BufferedWriter arquivo) throws IOException {
        arquivo.write(url + " " + visitas + "\n");
    }
}
