package com.mycompany.app;

public record HistoricalProject(Project project, double developmentHours) {

    public HistoricalProject {
        if (project == null) {
            throw new IllegalArgumentException("El proyecto historico no puede estar vacio");
        }
        if (!Double.isFinite(developmentHours) || developmentHours < 0.0) {
            throw new IllegalArgumentException("Development Hours debe ser un numero finito no negativo");
        }
    }
}
