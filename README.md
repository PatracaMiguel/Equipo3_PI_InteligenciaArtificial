# Proyecto Final: Inteligencia Artificial
**Universidad Veracruzana**  
**Facultad de Contaduría y Administración · Región Coatzacoalcos-Minatitlán**  
**Licenciatura en Ingeniería de Software**  
**Docente:** Ángel Yram González Bartolo  
**Caso de Estudio:** Sistema Inteligente de Control de Semáforos (Optimización de Tiempos en Verde)

---

## Integrantes del Equipo

| Nombre Completo | Matrícula | Rol / Aportación |
| :--- | :--- | :--- |
| Miguel Angel Patraca Lagunes | zS23017349 | Líder técnico: administración del repositorio, integración del menú principal (`App`) y Hill Climbing |
| Nicole Paris Barradas Antonio | zS23017371 | Modelado del escenario y función de costo (Módulo 1) y comparación global de resultados (Módulo 9) |
| Diana Elisa Santos Cobaxin | zS23017370 | Algoritmo Genético (Módulos 7 y 8) y CSP (Módulo 10) |
| Salvador Martinez Jimenez | zS23017376 | Simulated Annealing (Módulos 5 y 6) y Clasificación con Discriminante Lineal (Módulo 11) |
| Rogelio Rojas Santos | zS23017358 | Agrupamiento K-Medias (Módulo 12), pruebas y documentación final |

---

## Descripción del Proyecto

El proyecto implementa un sistema inteligente integral para optimizar la distribución de tiempos de semáforos en una intersección con dos sentidos de circulación (**Norte-Sur** y **Este-Oeste**), combinando:
1. **Búsqueda heurística y estocástica:** Hill Climbing, Simulated Annealing y Algoritmo Genético para minimizar los tiempos de espera vehicular.
2. **Problema de Satisfacción de Restricciones (CSP):** Modelado formal y verificación de factibilidad sobre las soluciones obtenidas.
3. **Aprendizaje Automático Supervisado:** Clasificación de niveles de congestión mediante Discriminante Lineal unidimensional.
4. **Aprendizaje Automático No Supervisado:** Agrupamiento de niveles de tráfico vehicular mediante el algoritmo K-Medias ($k = 2$ o $k = 3$).

---

## Estructura del Repositorio

El repositorio se encuentra organizado de acuerdo con los lineamientos de la rúbrica oficial:

```text
├── data/                                 # Datos de entrenamiento y agrupamiento
│   ├── entrenamiento_discriminante.csv   # 20 muestras (10 por clase) para Discriminante Lineal
│   └── datos_agrupamiento.csv           # 24 mediciones vehiculares para K-Medias
├── docs/                                 # Documentación final
│   └── Equipo3_ProyectoIntregrador_02.pdf # Documento final del proyecto
├── resultados/                           # Salidas generadas por los algoritmos
│   ├── hill_climbing.txt
│   ├── simulated_annealing.txt
│   └── algoritmo_genetico.txt
├── src/                                  # Código fuente en Java
│   ├── AlgoritmoGenetico.java            # Módulos 7-8: Algoritmo Genético
│   ├── App.java                          # Menú principal integrado (Módulos 1 al 12)
│   ├── CompararResultados.java           # Módulo 9: Comparación global
│   ├── CSP.java                          # Módulo 10: Modelado y verificación de restricciones
│   ├── DiscriminanteLineal.java          # Módulo 11: Clasificador con discriminante lineal
│   ├── HillClimbing.java                 # Módulos 2-4: Búsqueda Local
│   ├── KMedias.java                      # Módulo 12: Agrupamiento con K-Medias
│   ├── Parametros.java                   # Módulo 1: Datos del escenario y función de costo
│   └── ResultadosIO.java                 # Manejo de persistencia de resultados
└── README.md                             # Descripción y manual de ejecución
```

---

## Descripción de Módulos Implementados

### Módulo 1: Inicialización y Datos del Escenario
* Modela la intersección con parámetros base: vehículos Norte-Sur ($40$), Este-Oeste ($30$), ciclo total de $120$ segundos y función de costo basada en tiempos de espera.

### Módulos 2 al 4: Búsqueda Local (Hill Climbing)
* Optimización iterativa mediante exploración de vecindad directa hasta estancarse en un óptimo local.

### Módulos 5 y 6: Búsqueda Estocástica (Simulated Annealing)
* Algoritmo de enfriamiento simulado con criterio de aceptación de Boltzmann ($e^{\Delta F / T}$) para escapar de óptimos locales.

### Módulos 7 y 8: Algoritmo Genético
* Algoritmo bioinspirado con población de $50$ individuos, selección por torneo, cruce uniforme y mutación con validación de ciclo.

### Módulo 9: Comparación Global de Resultados
* Tabla comparativa con costo final, iteraciones/generaciones y porcentaje de mejora entre los tres algoritmos.

### Módulo 10: Problema de Satisfacción de Restricciones (CSP)
* **Variables:** $V_{NS}, V_{EO} \in [10, 110]$ segundos.
* **Restricción Unaria 1 y 2 ($R_{U1}, R_{U2}$):** $15 \le V_{NS} \le 90$ y $15 \le V_{EO} \le 90$ (seguridad peatonal y límite contra inanición).
* **Restricción Binaria 1 y 2 ($R_{B1}, R_{B2}$):** $V_{NS} + V_{EO} \le 120$ y $|V_{NS} - V_{EO}| \le 50$ (coherencia de flujo y ciclo útil).
* **Restricción Global ($R_G$):** $V_{NS} + V_{EO} = 120$ y capacidad de desahogo $\ge 49.0$ vehículos (mínimo el $70\%$ del tráfico).
* **Función de verificación:** Evalúa y reporta el estatus de cada restricción y la factibilidad de las mejores soluciones de Hill Climbing, Simulated Annealing y Algoritmo Genético.

### Módulo 11: Clasificación con Discriminante Lineal
* **Clases:** *Tráfico Fluido* vs. *Tráfico Congestionado*.
* **Atributo numérico:** Tiempo promedio de espera vehicular (segundos).
* **Conjunto de entrenamiento:** $20$ muestras ($10$ por cada clase) en `data/entrenamiento_discriminante.csv`.
* **Cálculo de medias y punto de corte:** 
  $$\mu_1 = \text{media}(Fluido), \quad \mu_2 = \text{media}(Congestionado), \quad \text{Punto de corte} = \frac{\mu_1 + \mu_2}{2}$$
* **Clasificación de nuevos casos:** Evalúa al menos 5 mediciones nuevas mostrando el cálculo paso a paso y la clase asignada.

### Módulo 12: Agrupamiento con K-Medias
* Agrupa $24$ mediciones de flujo vehicular del caso de estudio usando $k = 3$ (o $k = 2$).
* Muestra en consola cada iteración con la reasignación de datos a los clusters y el desplazamiento de los centroides hasta su convergencia.
* Proporciona la interpretación semántica de cada grupo (Tráfico Ligero, Tráfico Moderado, Tráfico Saturado).

---

## Instrucciones de Compilación y Ejecución

### Prerrequisitos
* Tener instalado el **Java Development Kit (JDK 8 o superior)**.

### 1. Compilación
Desde la raíz del proyecto, compilar todos los archivos `.java` hacia la carpeta `bin/`:

```bash
javac -encoding UTF-8 -d bin src/*.java
```

### 2. Ejecución
Ejecutar el sistema integrado con el menú principal:

```bash
java -cp bin App
```

### 3. Opciones del Menú
Al iniciar el programa se presentará el menú interactivo:
* `[1]` Cargar parámetros y escenario
* `[2]` Ejecutar Hill Climbing
* `[3]` Ejecutar Simulated Annealing
* `[4]` Ejecutar Algoritmo Genético
* `[5]` Comparar resultados
* `[6]` Módulo 10: CSP (Verificación de factibilidad)
* `[7]` Módulo 11: Clasificación con Discriminante Lineal
* `[8]` Módulo 12: Agrupamiento con K-Medias
* `[9]` Ejecutar demostración completa (Módulos 1 al 12)
* `[0]` Salir
