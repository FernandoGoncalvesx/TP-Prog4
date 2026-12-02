import java.io.IOException;

// Uso: java Main <entrada> <saida> <NUM_ENTIDADES> [NUM_FITAS] [--stats]
public class Main {
    public static void main(String[] args) {
        boolean stats = args.length > 0 && args[args.length - 1].equals("--stats");
        int quantidade = stats ? args.length - 1 : args.length;
        if (quantidade != 3 && quantidade != 4) {
            System.err.println("Uso: java Main <entrada> <saida> <NUM_ENTIDADES> [NUM_FITAS] [--stats]");
            System.exit(1);
        }
        try {
            int m = Integer.parseInt(args[2]);
            int f = quantidade == 4 ? Integer.parseInt(args[3]) : 0; // 0 = padrao (n/m)
            OrdenadorExterno.ordenar(args[0], args[1], m, f);
            if (stats) Contadores.imprimir();
        } catch (NumberFormatException e) {
            System.err.println("Erro: numero invalido (" + e.getMessage() + ")");
            System.exit(1);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Erro: " + e.getMessage());
            System.exit(1);
        }
    }
}
