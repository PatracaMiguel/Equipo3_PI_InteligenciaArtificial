import java.util.Scanner;

public class App {

    public static void main(String[] args) throws Exception {

        System.out.println("Sistema Inteligente de Control de Semáforos");
        System.out.println("Caso de estudio: Optimización, Restricciones y Aprendizaje Automático");
        System.out.println("en la distribución de tiempos de luz verde de semáforos.");

        Scanner entrada = new Scanner(System.in);
        HillClimbing hc = new HillClimbing();
        SimulatedAnnealing sa = new SimulatedAnnealing();
        AlgoritmoGenetico ag = new AlgoritmoGenetico(50, 100, 0.8, 0.05);
        int opcion;

        do {
            System.out.println("\nElige una de las siguientes opciones:");
            System.out.println("1. Módulo 1: Cargar parámetros e inicializar escenario");
            System.out.println("2. Módulos 2-4: Ejecutar Hill Climbing");
            System.out.println("3. Módulos 5-6: Ejecutar Simulated Annealing");
            System.out.println("4. Módulos 7-8: Ejecutar Algoritmo Genético");
            System.out.println("5. Módulo 9: Comparar resultados");
            System.out.println("6. Módulo 10: Modelado y verificación de restricciones (CSP)");
            System.out.println("7. Módulo 11: Clasificación con Discriminante Lineal");
            System.out.println("8. Módulo 12: Agrupamiento con K-Medias");
            System.out.println("9. Ejecutar demostración completa (Módulos 1 al 12)");
            System.out.println("0. Salir");
            System.out.print("Opción: ");

            while (!entrada.hasNextInt()) {
                System.out.print("Entrada inválida. Ingrese un número correcto: ");
                entrada.next();
            }
            opcion = entrada.nextInt();

            switch (opcion) {

                case 1:
                    Parametros.cargarParametros();
                    break;

                case 2:
                    System.out.println("\nEjecutando Hill Climbing");
                    hc.ejecutar();
                    break;

                case 3:
                    System.out.println("\nEjecutando Simulated Annealing");
                    sa.ejecutar();
                    break;

                case 4:
                    System.out.println("\nEjecutando Algoritmo Genético");
                    ag.ejecutar();
                    break;

                case 5:
                    System.out.println("\nMódulo 9: Comparación de Resultados");
                    CompararResultados.compararResultados();
                    break;

                case 6:
                    System.out.println("\nMódulo 10: Problema de Satisfacción de Restricciones (CSP)");
                    CSP.ejecutar();
                    break;

                case 7:
                    System.out.println("\nMódulo 11: Clasificación con Discriminante Lineal");
                    DiscriminanteLineal.ejecutar();
                    break;

                case 8:
                    System.out.println("\nMódulo 12: Agrupamiento con K-Medias");
                    System.out.println("Seleccione k (2 o 3, por defecto 3):");
                    System.out.println("1. k = 3 (Tráfico Ligero, Moderado, Saturado)");
                    System.out.println("2. k = 2 (Tráfico Aceptable, Congestionado)");
                    System.out.print("Opción: ");
                    while (!entrada.hasNextInt()) {
                        System.out.print("Entrada inválida. Ingrese un número correcto: ");
                        entrada.next();
                    }
                    int optK = entrada.nextInt();
                    if (optK == 2) {
                        KMedias.ejecutarConK(2);
                    } else {
                        KMedias.ejecutarConK(3);
                    }
                    break;

                case 9:
                    System.out.println("\nEjecución integrada de todos los módulos (1 al 12)");

                    System.out.println("\nPaso 1: Módulo 1 (Cargar parámetros)");
                    Parametros.cargarParametros();

                    System.out.println("\nPaso 2: Módulos 2-4 (Hill Climbing)");
                    hc.ejecutar();

                    System.out.println("\nPaso 3: Módulos 5-6 (Simulated Annealing)");
                    sa.ejecutar();

                    System.out.println("\nPaso 4: Módulos 7-8 (Algoritmo Genético)");
                    ag.ejecutar();

                    System.out.println("\nPaso 5: Módulo 9 (Comparación de Resultados)");
                    CompararResultados.compararResultados();

                    System.out.println("\nPaso 6: Módulo 10 (Verificación de Restricciones CSP)");
                    CSP.ejecutar();

                    System.out.println("\nPaso 7: Módulo 11 (Clasificación con Discriminante Lineal)");
                    DiscriminanteLineal.ejecutar();

                    System.out.println("\nPaso 8: Módulo 12 (Agrupamiento con K-Medias)");
                    KMedias.ejecutarConK(3);

                    System.out.println("\nFin de la ejecución integrada.");
                    break;

                case 0:
                    System.out.println("\nSaliendo del programa");
                    break;

                default:
                    System.out.println("\nOpción inválida. Ingrese un número correcto.");
            }

        } while (opcion != 0);

        entrada.close();
    }
}
