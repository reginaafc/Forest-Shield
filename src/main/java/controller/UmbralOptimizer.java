package controller;

import model.HistorialSensor;
import java.util.List;

/**
 * Algoritmo de búsqueda ternaria para optimizar umbrales
 * minimizando el número de alarmas (lecturas sobre umbral).
 */
public class UmbralOptimizer {
    private static final double EPS = 0.01;

    /**
     * Encuentra el umbral óptimo en una función unimodal.
     * @param datos lista de lecturas históricas
     * @return umbral que minimiza el coste
     */
    public double findOptimalThreshold(List<HistorialSensor> datos) {
        double lo = datos.stream().mapToDouble(HistorialSensor::getValor).min().orElse(0);
        double hi = datos.stream().mapToDouble(HistorialSensor::getValor).max().orElse(100);

        while (hi - lo > EPS) {
            double m1 = lo + (hi - lo) / 3.0;
            double m2 = hi - (hi - lo) / 3.0;
            if (coste(m1, datos) > coste(m2, datos)) lo = m1;
            else hi = m2;
        }
        return (lo + hi) / 2.0;
    }

    /**
     * Cuenta cuántas lecturas superan el umbral t.
     */
    private int coste(double t, List<HistorialSensor> datos) {
        int count = 0;
        for (HistorialSensor h : datos) {
            if (h.getValor() > t) count++;
        }
        return count;
    }
}
