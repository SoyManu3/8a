package com.mycompany.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class App {

    public static void main(String[] args) {
        if (args.length != 2 || !args[0].equalsIgnoreCase("regression")) {
            System.out.println("Uso: java ... regression <entrada.txt>");
            return;
        }
        runRegression(args[1]);
    }

    private static void runRegression(String inputFile) {
        try {
            RegressionInput input = readInput(Path.of(inputFile));
            List<HistoricalProject> history = input.history();
            Project newProject = input.newProject();
            RegressionModel model = RegressionModel.fit(history);
            int degreesOfFreedom = history.size() - 4;
            double tCritical = tCritical(degreesOfFreedom, 0.35);
            PredictionInterval interval =
                    PredictionInterval.calculate(model, history, newProject, tCritical);
            System.out.print(formatRegressionResults(model, newProject, interval));
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
        }
    }

    static RegressionInput readInput(Path file) throws IOException {
        List<HistoricalProject> history = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);
        Project newProject = null;
        boolean firstDataLine = true;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] fields = line.split(",", -1);
            if (fields[0].trim().equalsIgnoreCase("NEW_PROJECT")) {
                if (newProject != null || fields.length != 4) {
                    throw new IllegalArgumentException(
                            "Linea " + (i + 1) + ": NEW_PROJECT debe aparecer una vez con tres valores");
                }
                try {
                    newProject = new Project(
                            Double.parseDouble(fields[1].trim()),
                            Double.parseDouble(fields[2].trim()),
                            Double.parseDouble(fields[3].trim()));
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException(
                            "Linea " + (i + 1) + ": los valores de NEW_PROJECT deben ser numericos");
                }
                firstDataLine = false;
                continue;
            }
            if (newProject != null) {
                throw new IllegalArgumentException(
                        "Linea " + (i + 1) + ": no puede haber datos despues de NEW_PROJECT");
            }
            if (firstDataLine && isHeader(fields)) {
                firstDataLine = false;
                continue;
            }
            firstDataLine = false;
            if (fields.length != 4) {
                throw new IllegalArgumentException(
                        "Linea " + (i + 1) + ": se esperaban cuatro valores (Added, Reused, Modified, Hours)");
            }
            try {
                Project project = new Project(
                        Double.parseDouble(fields[0].trim()),
                        Double.parseDouble(fields[1].trim()),
                        Double.parseDouble(fields[2].trim()));
                double hours = Double.parseDouble(fields[3].trim());
                history.add(new HistoricalProject(project, hours));
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Linea " + (i + 1) + ": todos los valores deben ser numericos");
            }
        }
        if (history.isEmpty()) {
            throw new IllegalArgumentException("El archivo no contiene datos historicos");
        }
        if (newProject == null) {
            throw new IllegalArgumentException(
                    "Faltan los datos del nuevo proyecto; agregue NEW_PROJECT,Added LOC,Reused LOC,Modified LOC");
        }
        return new RegressionInput(history, newProject);
    }

    private static boolean isHeader(String[] fields) {
        return fields.length == 4 && fields[0].trim().equalsIgnoreCase("Added LOC (w)");
    }

    static String formatRegressionResults(
            RegressionModel model, Project newProject, PredictionInterval interval) {
        double[] beta = model.coefficients();
        return String.format(
                Locale.US,
                "β0\t%.6f%nβ1\t%.6f%nβ2\t%.6f%nβ3\t%.6f%n"
                        + "Projected Hours\t%.2f%nUPI (70%%)\t%.2f%nLPI (70%%)\t%.2f%n",
                beta[0], beta[1], beta[2], beta[3],
                model.predict(newProject), interval.upper(), interval.lower());
    }

    public static double tCritical(int dof, double p) {
        return new Logic(dof, p).findX();
    }
}
