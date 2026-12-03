import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

// Intercalar-Fitas: coloca no heap a primeira entidade de cada fita; depois tira a maior,
// escreve na saida e coloca no heap a proxima entidade da mesma fita, ate o heap esvaziar.
public class Intercalador {

    static void intercalar(File[] fitas, File saida) throws IOException {
        BufferedReader[] leitores = new BufferedReader[fitas.length];
        HeapMaximo heap = new HeapMaximo(fitas.length);
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(saida))) {
            // Primeira entidade de cada fita
            for (int i = 0; i < fitas.length; i++) {
                leitores[i] = new BufferedReader(new FileReader(fitas[i]));
                Entidade e = Entidade.ler(leitores[i]);
                if (e != null) heap.inserir(new HeapMaximo.No(e, i));
            }
            while (!heap.vazio()) {
                HeapMaximo.No maior = heap.extrair();
                maior.entidade.escrever(escritor);
                // Repoe com a proxima entidade da fita de onde a maior veio
                Entidade proxima = Entidade.ler(leitores[maior.fita]);
                if (proxima != null) heap.inserir(new HeapMaximo.No(proxima, maior.fita));
            }
        } finally {
            for (BufferedReader leitor : leitores) if (leitor != null) leitor.close();
        }
        for (File fita : fitas) fita.delete(); // fitas ja intercaladas nao sao mais necessarias
    }
}
