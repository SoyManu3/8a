package com.mycompany.app;

public record Project(double addedLoc, double reusedLoc, double modifiedLoc) {

    public Project {
        requireNonNegativeFinite(addedLoc, "Added LOC");
        requireNonNegativeFinite(reusedLoc, "Reused LOC");
        requireNonNegativeFinite(modifiedLoc, "Modified LOC");
    }

    private static void requireNonNegativeFinite(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(name + " debe ser un numero finito no negativo");
        }
    }
}
