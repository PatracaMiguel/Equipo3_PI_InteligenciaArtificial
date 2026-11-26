import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

public class ResultadosIO {

    public static class Resultado {
        public final double costoFinal;
        public final int iteraciones;
        public final int[] mejorSolucion;

        public Resultado(double costoFinal, int iteraciones, int[] mejorSolucion) {
            this.costoFinal = costoFinal;
            this.iteraciones = iteraciones;
            this.mejorSolucion = mejorSolucion;
        }
    }

    public static void guardar(String archivo, double costo, int iteraciones, int[] solucion) {
        try {
            Path ruta = Paths.get(archivo);
            if (ruta.getParent() != null) {
                Files.createDirectories(ruta.getParent());
            }

            StringBuilder contenido = new StringBuilder();
            contenido.append("CostoFinal: ").append(String.format(Locale.US, "%.2f", costo)).append('\n');
            contenido.append("Iteraciones: ").append(iteraciones).append('\n');
            contenido.append("MejorSolucion: ").append(formatearValores(solucion)).append('\n');

            Files.write(ruta, contenido.toString().getBytes(StandardCharsets.UTF_8));
            System.out.println("Resultados guardados en: " + archivo);
        } catch (IOException e) {
            System.out.println("No se pudo guardar el archivo: " + archivo);
        }
    }

    public static Resultado cargar(String archivo) {
        try {
            Path ruta = Paths.get(archivo);
            if (!Files.exists(ruta)) {
                return null;
            }

            List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);

            double costo = 0.0;
            int iteraciones = 0;
            int[] solucion = new int[0];
            boolean encontreCosto = false;
            boolean encontreIteraciones = false;

            for (String linea : lineas) {
                String limpia = linea.trim();
                if (limpia.startsWith("CostoFinal:")) {
                    costo = Double.parseDouble(valorDe(limpia));
                    encontreCosto = true;
                } else if (limpia.startsWith("Iteraciones:")) {
                    iteraciones = Integer.parseInt(valorDe(limpia));
                    encontreIteraciones = true;
                } else if (limpia.startsWith("MejorSolucion:")) {
                    solucion = parsearValores(valorDe(limpia));
                }
            }

            if (!encontreCosto || !encontreIteraciones) {
                System.out.println("Archivo de resultados con formato inválido: " + archivo);
                return null;
            }

            return new Resultado(costo, iteraciones, solucion);
        } catch (Exception e) {
            System.out.println("No se pudo leer el archivo de resultados: " + archivo);
            return null;
        }
    }

    private static String formatearValores(int[] valores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valores.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(valores[i]);
        }
        return sb.toString();
    }

    private static int[] parsearValores(String texto) {
        String limpio = texto.trim();
        if (limpio.isEmpty()) {
            return new int[0];
        }
        String[] partes = limpio.split(",");
        int[] valores = new int[partes.length];
        for (int i = 0; i < partes.length; i++) {
            valores[i] = Integer.parseInt(partes[i].trim());
        }
        return valores;
    }

    private static String valorDe(String linea) {
        int indice = linea.indexOf(':');
        if (indice < 0) {
            return "";
        }
        return linea.substring(indice + 1).trim();
    }
}