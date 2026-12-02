// Heap maximo feito a mao em um vetor. A raiz e sempre a entidade que vem primeiro na saida.
// Cada no guarda tambem de qual fita a entidade veio, para saber de onde ler a proxima.
public class HeapMaximo {

    static class No {
        Entidade entidade;
        int fita; // fita de origem

        No(Entidade entidade, int fita) {
            this.entidade = entidade;
            this.fita = fita;
        }
    }

    private No[] v;
    private int tamanho = 0;

    HeapMaximo(int capacidade) {
        v = new No[capacidade];
    }

    boolean vazio() {
        return tamanho == 0;
    }

    // Coloca o no no fim e sobe enquanto ele tiver prioridade sobre o pai.
    void inserir(No no) {
        int i = tamanho++;
        while (i > 0 && precede(no, v[(i - 1) / 2])) {
            v[i] = v[(i - 1) / 2];
            Contadores.movimentacoesHeap++;
            i = (i - 1) / 2;
        }
        v[i] = no;
        Contadores.movimentacoesHeap++;
    }

    // Tira a raiz; o ultimo no vai para o topo e desce ate o lugar certo.
    No extrair() {
        No raiz = v[0];
        No ultimo = v[--tamanho];
        v[tamanho] = null;
        int i = 0;
        while (2 * i + 1 < tamanho) {
            int filho = 2 * i + 1;
            if (filho + 1 < tamanho && precede(v[filho + 1], v[filho])) filho++; // escolhe o maior filho
            if (!precede(v[filho], ultimo)) break;
            v[i] = v[filho];
            Contadores.movimentacoesHeap++;
            i = filho;
        }
        if (tamanho > 0) {
            v[i] = ultimo;
            Contadores.movimentacoesHeap++;
        }
        return raiz;
    }

    private boolean precede(No a, No b) {
        Contadores.comparacoesHeap++;
        return Entidade.precede(a.entidade, b.entidade);
    }
}
