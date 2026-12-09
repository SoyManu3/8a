package com.mycompany.app;

import java.util.List;

public record PredictionInterval(double standardDeviation, double range, double lower, double upper) {

    public static PredictionInterval calculate(
            RegressionModel model, List<HistoricalProject> history, Project newProject, double tCritical) {
        if (model == null || history == null || newProject == null) {
            throw new IllegalArgumentException("Faltan datos para calcular el intervalo de prediccion");
        }
        int sampleSize = history.size();
        if (sampleSize <= 4) {
            throw new IllegalArgumentException(
                    "Se necesitan al menos cinco proyectos historicos para calcular la varianza");
        }
        if (!Double.isFinite(tCritical) || tCritical <= 0.0) {
            throw new IllegalArgumentException("El valor critico t debe ser positivo y finito");
        }

        double residualSumSquares = 0.0;
        double[] means = new double[3];
        for (HistoricalProject record : history) {
            if (record == null) {
                throw new IllegalArgumentException("Los datos historicos no pueden estar incompletos");
            }
            Project project = record.project();
            means[0] += project.addedLoc();
            means[1] += project.reusedLoc();
            means[2] += project.modifiedLoc();
            double residual = record.developmentHours() - model.predict(project);
            residualSumSquares += residual * residual;
        }
        for (int i = 0; i < means.length; i++) {
            means[i] /= sampleSize;
        }

        double[] sumSquaredDistances = new double[3];
        for (HistoricalProject record : history) {
            Project project = record.project();
            double[] values = {project.addedLoc(), project.reusedLoc(), project.modifiedLoc()};
            for (int i = 0; i < values.length; i++) {
                double distance = values[i] - means[i];
                sumSquaredDistances[i] += distance * distance;
            }
        }

        double leverage = 1.0 + 1.0 / sampleSize;
        double[] newValues = {
                newProject.addedLoc(), newProject.reusedLoc(), newProject.modifiedLoc()
        };
        for (int i = 0; i < newValues.length; i++) {
            if (sumSquaredDistances[i] == 0.0) {
                throw new IllegalArgumentException(
                        "No se puede calcular el intervalo: una variable historica no tiene variacion");
            }
            double distance = newValues[i] - means[i];
            leverage += distance * distance / sumSquaredDistances[i];
        }

        double variance = residualSumSquares / (sampleSize - 4.0);
        double standardDeviation = Math.sqrt(variance);
        double range = tCritical * standardDeviation * Math.sqrt(leverage);
        double projectedHours = model.predict(newProject);
        if (!Double.isFinite(range) || !Double.isFinite(projectedHours)) {
            throw new IllegalArgumentException("El intervalo de prediccion no es finito");
        }
        return new PredictionInterval(
                standardDeviation, range, projectedHours - range, projectedHours + range);
    }
}
