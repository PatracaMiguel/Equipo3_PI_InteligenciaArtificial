import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Módulo 11: Clasificación con Discriminante Lineal
 * Caso de Estudio: Clasificación del Estado del Tráfico en la Intersección
 */
public class DiscriminanteLineal {

    public static final String CLASE_1 = "Tráfico Fluido";
    public static final String CLASE_2 = "Tráfico Congestionado";
    public static final String ATRIBUTO = "Tiempo promedio de espera vehicular (segundos)";

    public static class CasoPrueba {
        public final double valor;
        public final String descripcion;

        public CasoPrueba(double valor, String descripcion) {
            this.valor = valor;
            this.descripcion = descripcion;
        }
    }

    public static void cargarDatos(List<Double> clase1, List<Double> clase2) {
        String archivo = "data/entrenamiento_discriminante.csv";
        boolean leidoConExito = false;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLinea = true;
            while ((linea = br.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }
                String[] partes = linea.split(",");
                if (partes.length >= 2) {
                    double valor = Double.parseDouble(partes[0].trim());
                    String etiqueta = partes[1].trim();
                    if (etiqueta.equalsIgnoreCase("Trafico_Fluido")) {
                        clase1.add(valor);
                    } else if (etiqueta.equalsIgnoreCase("Trafico_Congestionado")) {
                        clase2.add(valor);
                    }
                }
            }
            if (clase1.size() >= 10 && clase2.size() >= 10) {
                leidoConExito = true;
            }
        } catch (IOException | NumberFormatException e) {
            leidoConExito = false;
        }

        if (!leidoConExito) {
            clase1.clear();
            clase2.clear();
            double[] datosFluido = { 12.5, 14.0, 9.8, 16.2, 11.0, 18.5, 13.2, 15.8, 10.5, 17.0 };
            double[] datosCongestion = { 42.0, 55.4, 48.2, 60.1, 38.5, 52.0, 46.8, 58.3, 44.1, 63.5 };
            for (double d : datosFluido) clase1.add(d);
            for (double d : datosCongestion) clase2.add(d);
        }
    }

    public static double calcularMedia(List<Double> datos) {
        double suma = 0.0;
        for (double d : datos) {
            suma += d;
        }
        return suma / datos.size();
    }

    public static void main(String[] args) {
        ejecutar();
    }

    public static void ejecutar() {
        System.out.println("\nMódulo 11: Clasificación con Discriminante Lineal (1D)");
        System.out.println("Caso de estudio: Clasificación de la condición de tráfico de la intersección");
        System.out.println("Atributo numérico: " + ATRIBUTO);
        System.out.println("Clase 1: " + CLASE_1 + " (Nivel de servicio óptimo)");
        System.out.println("Clase 2: " + CLASE_2 + " (Nivel de servicio saturado)");

        List<Double> datosClase1 = new ArrayList<>();
        List<Double> datosClase2 = new ArrayList<>();
        cargarDatos(datosClase1, datosClase2);

        System.out.println("\n1. Datos de entrenamiento (10 por clase):");
        System.out.printf("   %s (%d muestras):%n     ", CLASE_1, datosClase1.size());
        for (int i = 0; i < datosClase1.size(); i++) {
            System.out.printf(Locale.US, "%.1f%s", datosClase1.get(i), (i == datosClase1.size() - 1 ? "" : ", "));
        }
        System.out.println();

        System.out.printf("   %s (%d muestras):%n     ", CLASE_2, datosClase2.size());
        for (int i = 0; i < datosClase2.size(); i++) {
            System.out.printf(Locale.US, "%.1f%s", datosClase2.get(i), (i == datosClase2.size() - 1 ? "" : ", "));
        }
        System.out.println();

        double mediaClase1 = calcularMedia(datosClase1);
        double mediaClase2 = calcularMedia(datosClase2);
        double puntoCorte = (mediaClase1 + mediaClase2) / 2.0;

        System.out.println("\n2. Cálculo de parámetros del modelo:");
        System.out.printf(Locale.US, "   Media de Clase 1 (mu1 - Fluido): %.3f segundos%n", mediaClase1);
        System.out.printf(Locale.US, "   Media de Clase 2 (mu2 - Congestionado): %.3f segundos%n", mediaClase2);
        System.out.println("   Fórmula: Punto de Corte = (mu1 + mu2) / 2");
        System.out.printf(Locale.US, "   Punto de Corte = (%.3f + %.3f) / 2 = %.3f segundos%n",
                mediaClase1, mediaClase2, puntoCorte);

        System.out.println("\n3. Regla de decisión:");
        System.out.printf(Locale.US, "   Si x <= %.3f s : Asignar a %s%n", puntoCorte, CLASE_1);
        System.out.printf(Locale.US, "   Si x >  %.3f s : Asignar a %s%n", puntoCorte, CLASE_2);

        System.out.println("\n4. Clasificación de casos nuevos:");
        CasoPrueba[] casosNuevos = new CasoPrueba[] {
            new CasoPrueba(13.4, "Medición matutina con bajo flujo"),
            new CasoPrueba(49.8, "Medición en hora pico vespertina"),
            new CasoPrueba(26.5, "Medición al mediodía"),
            new CasoPrueba(61.2, "Medición con bloqueo parcial de carril"),
            new CasoPrueba(33.0, "Medición cercana al umbral de corte"),
            new CasoPrueba(19.8, "Medición nocturna despejada")
        };

        for (int i = 0; i < casosNuevos.length; i++) {
            CasoPrueba cp = casosNuevos[i];
            String comparacion;
            String claseAsignada;
            if (cp.valor <= puntoCorte) {
                comparacion = String.format(Locale.US, "%.2f <= %.3f", cp.valor, puntoCorte);
                claseAsignada = CLASE_1;
            } else {
                comparacion = String.format(Locale.US, "%.2f > %.3f", cp.valor, puntoCorte);
                claseAsignada = CLASE_2;
            }

            System.out.printf(Locale.US, "   Caso %d: %.2f s | %s | Asignado a: %s (%s)%n",
                    (i + 1), cp.valor, comparacion, claseAsignada, cp.descripcion);
        }
        System.out.println();
    }
}
