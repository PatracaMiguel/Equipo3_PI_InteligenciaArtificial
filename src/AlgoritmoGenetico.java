import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

public class AlgoritmoGenetico {
    private double costoFinal;
    private int generacionesRealizadas;
    private int[] mejorSolucion;

    private int tamPoblacion;
    private int maxGeneraciones;
    private double probabilidadCruce;
    private double probabilidadMutacion;
    private Random random = new Random();

    public AlgoritmoGenetico(int tamPoblacion, int maxGeneraciones, double probabilidadCruce,
            double probabilidadMutacion) {
        this.tamPoblacion = tamPoblacion;
        this.maxGeneraciones = maxGeneraciones;
        this.probabilidadCruce = probabilidadCruce;
        this.probabilidadMutacion = probabilidadMutacion;
    }

    public static class Individuo {
        int[] cromosoma;
        double fitness;

        public Individuo(int[] cromosoma) {
            this.cromosoma = cromosoma;
            this.fitness = calcularCosto(cromosoma);
        }
    }

    private static double calcularCosto(int[] tiempos) {
        int vNS = tiempos[0];
        int vEO = tiempos[1];

        int rojoNS = Parametros.tiempoCiclo - vNS;
        int rojoEO = Parametros.tiempoCiclo - vEO;

        double esperaNS = Parametros.vehiculosNorteSur * Math.pow(rojoNS, 2) / (2.0 * Parametros.tiempoCiclo);
        double esperaEO = Parametros.vehiculosEsteOeste * Math.pow(rojoEO, 2) / (2.0 * Parametros.tiempoCiclo);

        double noLinealidad = 12.0 * Math.sin(vNS * 0.3);

        return esperaNS + esperaEO + noLinealidad;
    }

    public void ejecutar() {
        System.out.println("Iniciando Algoritmo Genético...");

        ArrayList<Individuo> poblacion = new ArrayList<>();

        for (int i = 0; i < tamPoblacion; i++) {
            int vNS = 10 + random.nextInt(Parametros.tiempoCiclo - 19);
            int vEO = Parametros.tiempoCiclo - vNS;
            poblacion.add(new Individuo(new int[] { vNS, vEO }));
        }

        poblacion.sort(Comparator.comparingDouble(ind -> ind.fitness));
        System.out.printf("Mejor individuo Generación 0 | Configuración: [NS: %ds, EO: %ds] | Costo: %.2f\n",
                poblacion.get(0).cromosoma[0], poblacion.get(0).cromosoma[1], poblacion.get(0).fitness);

        for (int gen = 1; gen <= maxGeneraciones; gen++) {
            ArrayList<Individuo> nuevaGeneracion = new ArrayList<>(poblacion);

            for (int i = 0; i < tamPoblacion / 2; i++) {
                Individuo padre1 = seleccionarPadre(poblacion);
                Individuo padre2 = seleccionarPadre(poblacion);

                int[] hijo1Cromosoma = padre1.cromosoma.clone();
                int[] hijo2Cromosoma = padre2.cromosoma.clone();

                if (random.nextDouble() < probabilidadCruce) {
                    int temp = hijo1Cromosoma[0];
                    hijo1Cromosoma[0] = hijo2Cromosoma[0];
                    hijo2Cromosoma[0] = temp;

                    hijo1Cromosoma[1] = Parametros.tiempoCiclo - hijo1Cromosoma[0];
                    hijo2Cromosoma[1] = Parametros.tiempoCiclo - hijo2Cromosoma[0];
                }

                hijo1Cromosoma = mutar(hijo1Cromosoma);
                hijo2Cromosoma = mutar(hijo2Cromosoma);

                nuevaGeneracion.add(new Individuo(hijo1Cromosoma));
                nuevaGeneracion.add(new Individuo(hijo2Cromosoma));
            }

            nuevaGeneracion.sort(Comparator.comparingDouble(ind -> ind.fitness));
            poblacion.clear();
            for (int i = 0; i < tamPoblacion; i++) {
                poblacion.add(nuevaGeneracion.get(i));
            }

            this.generacionesRealizadas = gen;

            if (gen % 20 == 0 || gen == maxGeneraciones) {
                System.out.printf("Generación %d | Mejor Costo: %.2f | Configuración: [NS: %ds, EO: %ds]\n",
                        gen, poblacion.get(0).fitness, poblacion.get(0).cromosoma[0], poblacion.get(0).cromosoma[1]);
            }
        }

        Individuo mejorGlobal = poblacion.get(0);
        this.costoFinal = mejorGlobal.fitness;
        this.mejorSolucion = mejorGlobal.cromosoma;

        System.out.println("Algoritmo Genético finalizado.");
        System.out.printf("Mejor Configuración de Semáforos Encontrada: [NS: %ds, EO: %ds]\n",
                this.mejorSolucion[0], this.mejorSolucion[1]);
        System.out.printf("Costo final obtenido: %.2f\n", this.costoFinal);
        System.out.println("Generaciones ejecutadas: " + this.generacionesRealizadas + "\n");

        ResultadosIO.guardar("resultados/algoritmo_genetico.txt",
                this.costoFinal, this.generacionesRealizadas, this.mejorSolucion);
    }

    private Individuo seleccionarPadre(ArrayList<Individuo> poblacion) {
        int idx1 = random.nextInt(poblacion.size());
        int idx2 = random.nextInt(poblacion.size());
        Individuo ind1 = poblacion.get(idx1);
        Individuo ind2 = poblacion.get(idx2);
        return (ind1.fitness < ind2.fitness) ? ind1 : ind2;
    }

    private int[] mutar(int[] cromosoma) {
        int[] mutado = cromosoma.clone();
        if (random.nextDouble() < probabilidadMutacion) {
            int delta = random.nextBoolean() ? 5 : -5;
            int nuevoNS = mutado[0] + delta;
            int nuevoEO = Parametros.tiempoCiclo - nuevoNS;

            if (nuevoNS >= 10 && nuevoNS <= (Parametros.tiempoCiclo - 10)) {
                mutado[0] = nuevoNS;
                mutado[1] = nuevoEO;
            }
        }
        return mutado;
    }

    public double getCostoFinal() {
        return costoFinal;
    }

    public int getIteraciones() {
        return generacionesRealizadas;
    }

    public int[] getMejorSolucion() {
        return mejorSolucion;
    }
}