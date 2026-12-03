// Quicksort feito a mao, usado para ordenar cada bloco na memoria.
//
// Pivo: mediana de tres (inicio, meio e fim). Com pivo fixo no primeiro ou ultimo elemento,
// um bloco ja ordenado ou invertido cairia no pior caso O(n^2); a mediana de tres evita isso.
//
// Particao de Hoare: um indice anda da esquerda para a direita e outro da direita para a
// esquerda; quando os dois param em elementos do lado errado, eles sao trocados.
// Elementos iguais ao pivo param os dois indices, o que divide o bloco ao meio mesmo
// quando ha muitos valores repetidos.
public class QuickSort {

    static void ordenar(Entidade[] v, int inicio, int fim) { // fim nao incluido
        while (fim - inicio > 1) {
            // Mediana de tres: deixa v[inicio] <= v[meio] <= v[fim-1] e usa v[meio] como pivo.
            int meio = (inicio + fim) / 2;
            if (precede(v[meio], v[inicio])) trocar(v, meio, inicio);
            if (precede(v[fim - 1], v[inicio])) trocar(v, fim - 1, inicio);
            if (precede(v[fim - 1], v[meio])) trocar(v, fim - 1, meio);
            Entidade pivo = v[meio];

            // Particao: no final, [inicio, j] vem antes do pivo e [i, fim) vem depois.
            int i = inicio, j = fim - 1;
            while (i <= j) {
                while (precede(v[i], pivo)) i++;
                while (precede(pivo, v[j])) j--;
                if (i <= j) {
                    trocar(v, i, j);
                    i++;
                    j--;
                }
            }

            // Chama a recursao so na parte menor e continua o laco na maior.
            // Assim a pilha de chamadas nunca passa de O(log n), sem risco de StackOverflowError.
            if (j - inicio < fim - i) {
                ordenar(v, inicio, j + 1);
                inicio = i;
            } else {
                ordenar(v, i, fim);
                fim = j + 1;
            }
        }
    }

    private static boolean precede(Entidade a, Entidade b) {
        Contadores.comparacoesQuick++;
        return Entidade.precede(a, b);
    }

    private static void trocar(Entidade[] v, int a, int b) {
        if (a == b) return;
        Entidade aux = v[a];
        v[a] = v[b];
        v[b] = aux;
        Contadores.movimentacoesQuick += 3; // uma troca = 3 atribuicoes
    }
}
