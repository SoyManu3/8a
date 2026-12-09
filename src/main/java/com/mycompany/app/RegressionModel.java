package com.mycompany.app;

import java.util.List;

public final class RegressionModel {

    private final double[] beta;

    private RegressionModel(double[] beta) {
        this.beta = beta.clone();
    }

    public static RegressionModel fit(List<HistoricalProject> history) {
        if (history == null || history.size() < 5) {
            throw new IllegalArgumentException(
                    "Se necesitan al menos cinco proyectos historicos (n mayor que 4)");
        }

        double[][] normalCoefficients = new double[4][4];
        double[] normalConstants = new double[4];
        for (HistoricalProject record : history) {
            if (record == null) {
                throw new IllegalArgumentException("Los datos historicos no pueden estar incompletos");
            }
            Project project = record.project();
            double[] values = {1.0, project.addedLoc(), project.reusedLoc(), project.modifiedLoc()};
            for (int row = 0; row < values.length; row++) {
                normalConstants[row] += values[row] * record.developmentHours();
                for (int column = 0; column < values.length; column++) {
                    normalCoefficients[row][column] += values[row] * values[column];
                }
            }
        }
        return new RegressionModel(GaussianElimination.solve(normalCoefficients, normalConstants));
    }

    public double[] coefficients() {
        return beta.clone();
    }

    public double predict(Project project) {
        if (project == null) {
            throw new IllegalArgumentException("Los datos del nuevo proyecto no pueden estar vacios");
        }
        double prediction = beta[0]
                + beta[1] * project.addedLoc()
                + beta[2] * project.reusedLoc()
                + beta[3] * project.modifiedLoc();
        if (!Double.isFinite(prediction)) {
            throw new IllegalArgumentException("La estimacion no es un numero finito");
        }
        return prediction;
    }
}
