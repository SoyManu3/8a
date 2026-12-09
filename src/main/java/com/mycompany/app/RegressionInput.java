package com.mycompany.app;

import java.util.List;

public record RegressionInput(List<HistoricalProject> history, Project newProject) {

    public RegressionInput {
        history = List.copyOf(history);
        if (newProject == null) {
            throw new IllegalArgumentException("Los datos del nuevo proyecto no pueden estar vacios");
        }
    }
}
