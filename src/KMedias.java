import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Módulo 12: Agrupamiento con K-Medias (K-Means)
 * Caso de Estudio: Agrupamiento de Afluencia Vehicular / Carga de Tráfico por Ciclo
 */
public class KMedias {

    public static List<Double> cargarDatos() {
        List<Double> datos = new ArrayList<>();
        String archivo = "data/datos_agrupamiento.csv";

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primera = true;
            while ((linea = br.readLine()) != null) {
                if (primera) {
                    primera = false;
                    continue;
                }
                String[] partes = linea.split(",");
                if (partes.length >= 2) {
                    datos.add(Double.parseDouble(partes[1].trim()));
                }
            }
        } catch (IOException | NumberFormatException e) {
            datos.clear();
        }

        if (datos.size() < 20) {
            datos.clear();
            double[] porDefecto = {
                18.0, 22.0, 15.0, 25.0, 19.0, 21.0, 20.0, 24.0,
                45.0, 52.0, 48.0, 50.0, 43.0, 55.0, 49.0, 53.0,
                82.0, 90.0, 85.0, 95.0, 88.0, 92.0, 87.0, 91.0
            };
            for (double d : porDefecto) {
                datos.add(d);
            }
        }
        return datos;
    }

    public static void main(String[] args) {
        ejecutar();
    }

    public static void ejecutar() {
        ejecutarConK(3);
    }

    public static void ejecutarConK(int k) {
        System.out.println("\nMódulo 12: Agrupamiento con K-Medias");
        System.out.println("Caso de estudio: Agrupamiento de mediciones de afluencia vehicular por ciclo");
        System.out.printf("Número de grupos (K): %d%n", k);

        List<Double> datos = cargarDatos();
        System.out.printf("Cantidad de datos numéricos a agrupar: %d%n", datos.size());
        System.out.print("Datos (vehículos/ciclo): ");
        for (int i = 0; i < datos.size(); i++) {
            System.out.printf(Locale.US, "%.0f%s", datos.get(i), (i == datos.size() - 1 ? "" : ", "));
        }
        System.out.println("\n");

        double[] centroides = new double[k];
        double minVal = Collections.min(datos);
        double maxVal = Collections.max(datos);

        for (int j = 0; j < k; j++) {
            centroides[j] = minVal + j * (maxVal - minVal) / (k - 1);
        }

        System.out.println("1. Centroides iniciales:");
        for (int j = 0; j < k; j++) {
            System.out.printf(Locale.US, "   Centroide C%d inicial: %.2f%n", (j + 1), centroides[j]);
        }
        System.out.println();

        int iteracion = 0;
        boolean cambio = true;
        int[] asignaciones = new int[datos.size()];
        double toleranciaConvergencia = 0.0001;

        System.out.println("2. Iteraciones hasta convergencia:");

        while (cambio && iteracion < 50) {
            iteracion++;
            System.out.printf("\nIteración %d:%n", iteracion);

            for (int i = 0; i < datos.size(); i++) {
                double val = datos.get(i);
                int mejorC = 0;
                double mejorDist = Math.abs(val - centroides[0]);
                for (int j = 1; j < k; j++) {
                    double dist = Math.abs(val - centroides[j]);
                    if (dist < mejorDist) {
                        mejorDist = dist;
                        mejorC = j;
                    }
                }
                asignaciones[i] = mejorC;
            }

            for (int j = 0; j < k; j++) {
                System.out.printf("   Grupo %d (asignados a C%d = %.2f): ", (j + 1), (j + 1), centroides[j]);
                boolean primero = true;
                for (int i = 0; i < datos.size(); i++) {
                    if (asignaciones[i] == j) {
                        if (!primero) System.out.print(", ");
                        System.out.printf(Locale.US, "%.0f", datos.get(i));
                        primero = false;
                    }
                }
                System.out.println();
            }

            double[] nuevosCentroides = new double[k];
            int[] conteo = new int[k];

            for (int i = 0; i < datos.size(); i++) {
                int c = asignaciones[i];
                nuevosCentroides[c] += datos.get(i);
                conteo[c]++;
            }

            double maxCambio = 0.0;
            System.out.println("   Nuevos centroides:");
            for (int j = 0; j < k; j++) {
                if (conteo[j] > 0) {
                    nuevosCentroides[j] /= conteo[j];
                } else {
                    nuevosCentroides[j] = centroides[j];
                }
                double desplazamiento = Math.abs(nuevosCentroides[j] - centroides[j]);
                if (desplazamiento > maxCambio) {
                    maxCambio = desplazamiento;
                }
                System.out.printf(Locale.US, "     C%d anterior: %.2f a C%d nuevo: %.2f (desplazamiento: %.4f)%n",
                        (j + 1), centroides[j], (j + 1), nuevosCentroides[j], desplazamiento);
                centroides[j] = nuevosCentroides[j];
            }

            if (maxCambio <= toleranciaConvergencia) {
                cambio = false;
                System.out.printf("   Convergencia alcanzada en la iteración %d.%n", iteracion);
            }
        }

        System.out.println("\n3. Resultado final e interpretación:");

        String[] nombresGrupos;
        String[] interpretaciones;
        if (k == 3) {
            nombresGrupos = new String[] { "Tráfico Ligero", "Tráfico Moderado", "Tráfico Saturado / Hora Pico" };
            interpretaciones = new String[] {
                "Demanda baja: Requiere ciclos cortos de semáforo para no retener vehículos innecesariamente.",
                "Demanda media: Estado típico con distribución equitativa de tiempos en verde.",
                "Demanda crítica: Requiere priorizar fases en verde prolongadas o activación de onda verde."
            };
        } else {
            nombresGrupos = new String[] { "Tráfico Aceptable", "Tráfico Congestionado" };
            interpretaciones = new String[] {
                "Flujo regular que no satura la intersección.",
                "Flujo que sobrepasa la capacidad operativa habitual."
            };
        }

        for (int j = 0; j < k; j++) {
            int cuenta = 0;
            System.out.printf(Locale.US, "Grupo %d: %s%n", (j + 1), nombresGrupos[j]);
            System.out.printf(Locale.US, "  Centroide final: %.2f vehículos/ciclo%n", centroides[j]);
            System.out.print("  Elementos: ");
            boolean primero = true;
            for (int i = 0; i < datos.size(); i++) {
                if (asignaciones[i] == j) {
                    if (!primero) System.out.print(", ");
                    System.out.printf(Locale.US, "%.0f", datos.get(i));
                    primero = false;
                    cuenta++;
                }
            }
            System.out.printf(" (Total: %d datos)%n", cuenta);
            System.out.printf("  Interpretación: %s%n%n", interpretaciones[j]);
        }
    }
}
