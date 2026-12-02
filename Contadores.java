// Numeros usados na analise experimental, separados pelas duas fases.
public class Contadores {
    static long registros, blocos, fitas, passadas;
    static long comparacoesQuick, movimentacoesQuick; // fase 1
    static long comparacoesHeap, movimentacoesHeap;   // fase 2
    static double msGeracao, msIntercalacao;

    static void zerar() {
        registros = blocos = fitas = passadas = 0;
        comparacoesQuick = movimentacoesQuick = comparacoesHeap = movimentacoesHeap = 0;
        msGeracao = msIntercalacao = 0;
    }

    static void imprimir() {
        System.out.println("Registros (n): " + registros);
        System.out.println("Blocos (n/m): " + blocos);
        System.out.println("Fitas (f): " + fitas);
        System.out.println("Passadas de intercalacao: " + passadas);
        System.out.println("Fase 1 (geracao)     - tempo: " + msGeracao + " ms, comparacoes: "
                + comparacoesQuick + ", movimentacoes: " + movimentacoesQuick);
        System.out.println("Fase 2 (intercalacao) - tempo: " + msIntercalacao + " ms, comparacoes: "
                + comparacoesHeap + ", movimentacoes: " + movimentacoesHeap);
        System.out.println("Tempo total: " + (msGeracao + msIntercalacao) + " ms");
    }
}
