import java.util.Locale;

public class CompararResultados {

    private static final String RUTA_HILL_CLIMBING = "resultados/hill_climbing.txt";
    private static final String RUTA_SIMULATED_ANNEALING = "resultados/simulated_annealing.txt";
    private static final String RUTA_ALGORITMO_GENETICO = "resultados/algoritmo_genetico.txt";

    public static void compararResultados() {

        ResultadosIO.Resultado hill = ResultadosIO.cargar(RUTA_HILL_CLIMBING);
        ResultadosIO.Resultado sa = ResultadosIO.cargar(RUTA_SIMULATED_ANNEALING);
        ResultadosIO.Resultado ag = ResultadosIO.cargar(RUTA_ALGORITMO_GENETICO);

        if (hill == null || sa == null || ag == null) {
            System.out.println("No se encontraron los resultados guardados de todos los módulos.");
            System.out.println("Asegúrate de haber ejecutado previamente:");
            System.out.println("  1. Hill Climbing");
            System.out.println("  2. Simulated Annealing");
            System.out.println("  3. Algoritmo Genético");
            System.out.println("y después vuelve a seleccionar la opción 'Comparar resultados'.");
            return;
        }

        double mejoraSA = 0.0;
        if (hill.costoFinal > 0) {
            mejoraSA = (1.0 - sa.costoFinal / hill.costoFinal) * 100.0;
        }

        double mejoraAG = 0.0;
        if (hill.costoFinal > 0) {
            mejoraAG = (1.0 - ag.costoFinal / hill.costoFinal) * 100.0;
        }

        double mejoraAGvsSA = 0.0;
        if (sa.costoFinal > 0) {
            mejoraAGvsSA = (1.0 - ag.costoFinal / sa.costoFinal) * 100.0;
        }

        System.out.println("Comparación");
        System.out.printf(Locale.US, "%-21s | %10s | %11s | %18s%n",
                "Algoritmo", "Costo", "Iter./Gen.", "Configuración");
        System.out.printf(Locale.US, "%-21s | %10.2f | %11d | %18s%n",
                "Hill Climbing", hill.costoFinal, hill.iteraciones, formatearSolucion(hill.mejorSolucion));
        System.out.printf(Locale.US, "%-21s | %10.2f | %11d | %18s%n",
                "Simulated Annealing", sa.costoFinal, sa.iteraciones, formatearSolucion(sa.mejorSolucion));
        System.out.printf(Locale.US, "%-21s | %10.2f | %11d | %18s%n",
                "Algoritmo Genético", ag.costoFinal, ag.iteraciones, formatearSolucion(ag.mejorSolucion));

        System.out.printf(Locale.US, "Mejora de Simulated Annealing vs Hill Climbing: %.2f%%%n", mejoraSA);
        System.out.printf(Locale.US, "Mejora de Algoritmo Genético vs Hill Climbing: %.2f%%%n", mejoraAG);
        System.out.printf(Locale.US, "Mejora de Algoritmo Genético vs Simulated Annealing: %.2f%%%n", mejoraAGvsSA);

        if (ag.costoFinal < sa.costoFinal && ag.costoFinal < hill.costoFinal) {
            System.out.println("\nConclusión: El Algoritmo Genético superó a ambos métodos, demostrando que");
            System.out.println("la recombinación poblacional halló mejores regiones que la trayectoria única de SA.");
        } else if (sa.costoFinal < ag.costoFinal && sa.costoFinal < hill.costoFinal) {
            System.out.println("\nConclusión: Simulated Annealing obtuvo el costo más bajo, logrando un balance");
            System.out.println("de exploración/explotación superior al AG en el número de iteraciones fijado.");
        } else if (Math.abs(ag.costoFinal - sa.costoFinal) < 1e-4 && ag.costoFinal < hill.costoFinal) {
            System.out.println("\nConclusión: Tanto SA como AG convergieron al mismo costo óptimo, superando a HC.");
        } else {
            System.out.println("\nConclusión: Hill Climbing fue competitivo frente a los métodos estocásticos.");
        }
    }

    private static String formatearSolucion(int[] solucion) {
        if (solucion == null)
            return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < solucion.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(solucion[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}