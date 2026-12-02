// Quicksort feito a mao, usado para ordenar cada bloco na memoria.
//
// Pivo: mediana de tres (inicio, meio e fim). Com pivo fixo no primeiro ou ultimo elemento,
// um bloco ja ordenado ou invertido cairia no pior caso O(n^2); a mediana de tres evita isso.
//
// Particao em tres partes (menores | iguais ao pivo | maiores): os iguais ao pivo ja ficam
// no lugar certo e nao sao reprocessados, o que ajuda quando ha muitos valores repetidos.
public class QuickSort {

    static void ordenar(Entidade[] v, int inicio, int fim) { // fim nao incluido
        while (fim - inicio > 1) {
            // Mediana de tres: deixa v[inicio] <= v[meio] <= v[fim-1] e usa v[meio] como pivo.
            int meio = (inicio + fim) / 2;
            if (precede(v[meio], v[inicio])) trocar(v, meio, inicio);
            if (precede(v[fim - 1], v[inicio])) trocar(v, fim - 1, inicio);
            if (precede(v[fim - 1], v[meio])) trocar(v, fim - 1, meio);
            Entidade pivo = v[meio];

            // Particao: [inicio, menores) vem antes do pivo, [menores, atual) e igual,
            // [maiores, fim) vem depois do pivo.
            int menores = inicio, atual = inicio, maiores = fim;
            while (atual < maiores) {
                if (precede(v[atual], pivo)) {
                    trocar(v, menores++, atual++);
                } else if (precede(pivo, v[atual])) {
                    trocar(v, atual, --maiores);
                } else {
                    atual++;
                }
            }

            // Chama a recursao so na parte menor e continua o laco na maior.
            // Assim a pilha de chamadas nunca passa de O(log n), sem risco de StackOverflowError.
            if (menores - inicio < fim - maiores) {
                ordenar(v, inicio, menores);
                inicio = maiores;
            } else {
                ordenar(v, maiores, fim);
                fim = menores;
            }
        }
    }

    private static boolean precede(Entidade a, Entidade b) {
        Contadores.comparacoesQuick++;
        return Entidade.precede(a, b);
    }

    private static void trocar(Entidade[] v, int a, int b) {
        Entidade aux = v[a];
        v[a] = v[b];
        v[b] = aux;
        Contadores.movimentacoesQuick += 3; // uma troca = 3 atribuicoes
    }
}
