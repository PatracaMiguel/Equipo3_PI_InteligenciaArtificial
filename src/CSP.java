import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Módulo 10: Problema de Satisfacción de Restricciones (CSP)
 * Caso de Estudio: Control de Semáforos Inteligentes
 */
public class CSP {

    public static class ResultadoVerificacion {
        public final boolean esFactible;
        public final List<String> restriccionesCumplidas;
        public final List<String> restriccionesIncumplidas;

        public ResultadoVerificacion(boolean esFactible, List<String> cumplidas, List<String> incumplidas) {
            this.esFactible = esFactible;
            this.restriccionesCumplidas = cumplidas;
            this.restriccionesIncumplidas = incumplidas;
        }
    }

    /**
     * Muestra la formulación formal del CSP para el caso de estudio.
     */
    public static void mostrarModeladoCSP() {
        System.out.println("\nMódulo 10: Modelado del problema como CSP");
        System.out.println("1. Variables:");
        System.out.println("   V_NS: Tiempo de luz verde en sentido Norte-Sur (segundos).");
        System.out.println("   V_EO: Tiempo de luz verde en sentido Este-Oeste (segundos).");
        System.out.println("\n2. Dominios:");
        System.out.println("   D(V_NS) = { x in Z | 10 <= x <= 110 }");
        System.out.println("   D(V_EO) = { y in Z | 10 <= y <= 110 }");
        System.out.println("\n3. Restricciones definidas:");
        System.out.println("   Restricción Unaria 1 (R_U1):");
        System.out.println("     15 <= V_NS <= 90 (Garantiza paso peatonal minimo y evita esperas excesivas)");
        System.out.println("   Restricción Unaria 2 (R_U2):");
        System.out.println("     15 <= V_EO <= 90 (Garantiza paso peatonal minimo y evita esperas excesivas)");
        System.out.println("   Restricción Binaria 1 (R_B1):");
        System.out.println("     V_NS + V_EO <= 120 (No sobrepasar el tiempo total de ciclo de 120s)");
        System.out.println("   Restricción Binaria 2 (R_B2):");
        System.out.println("     |V_NS - V_EO| <= 50 (Equidad de flujo: previene inanición vehicular en un sentido)");
        System.out.println("   Restricción Global (R_G):");
        System.out.println("     (V_NS + V_EO == 120) Y (0.5*V_NS + 0.5*V_EO >= 49.0)");
        System.out.println("     (Aprovechamiento total del ciclo y desalojo minimo del 70% del tráfico total)\n");
    }

    /**
     * Función que verifica si una solución cumple todas las restricciones e indica cuáles incumple.
     */
    public static ResultadoVerificacion verificar(int[] solucion) {
        List<String> cumplidas = new ArrayList<>();
        List<String> incumplidas = new ArrayList<>();

        if (solucion == null || solucion.length < 2) {
            incumplidas.add("Solución nula o incompleta");
            return new ResultadoVerificacion(false, cumplidas, incumplidas);
        }

        int vNS = solucion[0];
        int vEO = solucion[1];

        // Restricción Unaria 1
        if (vNS >= 15 && vNS <= 90) {
            cumplidas.add(String.format(Locale.US, "R_U1 (15 <= V_NS <= 90): Cumple (V_NS = %d s)", vNS));
        } else {
            incumplidas.add(String.format(Locale.US, "R_U1 (15 <= V_NS <= 90): Incumple (V_NS = %d s fuera de rango seguro)", vNS));
        }

        // Restricción Unaria 2
        if (vEO >= 15 && vEO <= 90) {
            cumplidas.add(String.format(Locale.US, "R_U2 (15 <= V_EO <= 90): Cumple (V_EO = %d s)", vEO));
        } else {
            incumplidas.add(String.format(Locale.US, "R_U2 (15 <= V_EO <= 90): Incumple (V_EO = %d s fuera de rango seguro)", vEO));
        }

        // Restricción Binaria 1: Suma <= 120
        int sumaVerdes = vNS + vEO;
        if (sumaVerdes <= Parametros.tiempoCiclo) {
            cumplidas.add(String.format(Locale.US, "R_B1 (V_NS + V_EO <= %d): Cumple (Suma = %d s)", Parametros.tiempoCiclo, sumaVerdes));
        } else {
            incumplidas.add(String.format(Locale.US, "R_B1 (V_NS + V_EO <= %d): Incumple (Suma = %d s excede el ciclo)", Parametros.tiempoCiclo, sumaVerdes));
        }

        // Restricción Binaria 2: Diferencia <= 50
        int diferencia = Math.abs(vNS - vEO);
        if (diferencia <= 50) {
            cumplidas.add(String.format(Locale.US, "R_B2 (|V_NS - V_EO| <= 50): Cumple (Diferencia = %d s)", diferencia));
        } else {
            incumplidas.add(String.format(Locale.US, "R_B2 (|V_NS - V_EO| <= 50): Incumple (Diferencia = %d s provoca inanición)", diferencia));
        }

        // Restricción Global: Suma estricta de ciclo y capacidad de desalojo
        double capacidadDesalojo = (0.5 * vNS) + (0.5 * vEO);
        int vehiculosTotales = Parametros.vehiculosNorteSur + Parametros.vehiculosEsteOeste;
        double umbralDesalojo = vehiculosTotales * 0.70;

        boolean cumpleCicloEstricto = (sumaVerdes == Parametros.tiempoCiclo);
        boolean cumpleCapacidad = (capacidadDesalojo >= umbralDesalojo);

        if (cumpleCicloEstricto && cumpleCapacidad) {
            cumplidas.add(String.format(Locale.US,
                    "R_G (Global: Ciclo completo = %d y Desalojo >= %.1f veh): Cumple (Suma=%d, Desalojo=%.1f veh)",
                    Parametros.tiempoCiclo, umbralDesalojo, sumaVerdes, capacidadDesalojo));
        } else {
            String causa = !cumpleCicloEstricto ? "Suma de verdes no coincide con tiempo total" : "Capacidad de desalojo insuficiente";
            incumplidas.add(String.format(Locale.US,
                    "R_G (Global): Incumple (%s: Suma=%d s, Desalojo=%.1f/%.1f veh)",
                    causa, sumaVerdes, capacidadDesalojo, umbralDesalojo));
        }

        boolean esFactible = incumplidas.isEmpty();
        return new ResultadoVerificacion(esFactible, cumplidas, incumplidas);
    }

    /**
     * Evalúa y muestra la factibilidad de una solución concreta en consola.
     */
    public static void evaluarSolucion(String nombreMetodo, int[] solucion, double costo) {
        System.out.printf("\nEvaluando solución de %s:%n", nombreMetodo);
        if (solucion == null || solucion.length == 0) {
            System.out.println("   No hay solución registrada para este algoritmo.");
            System.out.println("   Ejecuta primero el algoritmo correspondiente desde el menú.");
            return;
        }

        System.out.printf(Locale.US, "   Configuración: [NS: %ds, EO: %ds] | Costo asociado: %.2f%n",
                solucion[0], solucion[1], costo);

        ResultadoVerificacion res = verificar(solucion);

        System.out.println("   Restricciones cumplidas:");
        for (String r : res.restriccionesCumplidas) {
            System.out.println("     - " + r);
        }

        if (!res.restriccionesIncumplidas.isEmpty()) {
            System.out.println("   Restricciones incumplidas:");
            for (String r : res.restriccionesIncumplidas) {
                System.out.println("     - " + r);
            }
        }

        System.out.print("   Veredicto final: ");
        if (res.esFactible) {
            System.out.println("Solución Factible (Cumple todas las restricciones del CSP)");
        } else {
            System.out.println("Solución No Factible (Incumple 1 o más restricciones)");
        }
    }

    public static void main(String[] args) {
        ejecutar();
    }

    public static void ejecutar() {
        mostrarModeladoCSP();

        ResultadosIO.Resultado hill = ResultadosIO.cargar("resultados/hill_climbing.txt");
        ResultadosIO.Resultado sa = ResultadosIO.cargar("resultados/simulated_annealing.txt");
        ResultadosIO.Resultado ag = ResultadosIO.cargar("resultados/algoritmo_genetico.txt");

        System.out.println("Verificación de factibilidad en las soluciones de los 3 algoritmos:");

        evaluarSolucion("1. Hill Climbing",
                hill != null ? hill.mejorSolucion : null,
                hill != null ? hill.costoFinal : -1);

        evaluarSolucion("2. Simulated Annealing",
                sa != null ? sa.mejorSolucion : null,
                sa != null ? sa.costoFinal : -1);

        evaluarSolucion("3. Algoritmo Genético",
                ag != null ? ag.mejorSolucion : null,
                ag != null ? ag.costoFinal : -1);

        System.out.println();
    }
}
