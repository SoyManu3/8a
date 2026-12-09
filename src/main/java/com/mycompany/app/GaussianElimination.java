package com.mycompany.app;

public final class GaussianElimination {

    private GaussianElimination() {
    }

    public static double[] solve(double[][] coefficients, double[] constants) {
        int size = constants.length;
        if (size == 0 || coefficients.length != size) {
            throw new IllegalArgumentException("La matriz del sistema debe ser cuadrada");
        }

        double[][] matrix = new double[size][size + 1];
        double matrixScale = 0.0;
        for (int row = 0; row < size; row++) {
            if (coefficients[row] == null || coefficients[row].length != size
                    || !Double.isFinite(constants[row])) {
                throw new IllegalArgumentException("La matriz del sistema contiene datos invalidos");
            }
            for (int column = 0; column < size; column++) {
                double value = coefficients[row][column];
                if (!Double.isFinite(value)) {
                    throw new IllegalArgumentException("La matriz del sistema contiene datos invalidos");
                }
                matrix[row][column] = value;
                matrixScale = Math.max(matrixScale, Math.abs(value));
            }
            matrix[row][size] = constants[row];
        }
        if (matrixScale == 0.0) {
            throw new IllegalArgumentException("El sistema es singular y no tiene solucion unica");
        }

        double pivotTolerance = matrixScale * 1e-12;
        for (int pivot = 0; pivot < size; pivot++) {
            int pivotRow = pivot;
            for (int row = pivot + 1; row < size; row++) {
                if (Math.abs(matrix[row][pivot]) > Math.abs(matrix[pivotRow][pivot])) {
                    pivotRow = row;
                }
            }
            if (Math.abs(matrix[pivotRow][pivot]) <= pivotTolerance) {
                throw new IllegalArgumentException("El sistema es singular y no tiene solucion unica");
            }

            double[] swap = matrix[pivot];
            matrix[pivot] = matrix[pivotRow];
            matrix[pivotRow] = swap;

            double pivotValue = matrix[pivot][pivot];
            for (int column = pivot; column <= size; column++) {
                matrix[pivot][column] /= pivotValue;
            }
            for (int row = pivot + 1; row < size; row++) {
                double factor = matrix[row][pivot];
                for (int column = pivot; column <= size; column++) {
                    matrix[row][column] -= factor * matrix[pivot][column];
                }
            }
        }

        double[] solution = new double[size];
        for (int row = size - 1; row >= 0; row--) {
            double value = matrix[row][size];
            for (int column = row + 1; column < size; column++) {
                value -= matrix[row][column] * solution[column];
            }
            solution[row] = value;
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("El sistema no produjo una solucion finita");
            }
        }
        return solution;
    }
}
