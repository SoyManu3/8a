package com.mycompany.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EightATest {

    @TempDir
    Path tempDir;

    @Test
    void reproducesOfficialTable1Results() {
        List<HistoricalProject> history = List.of(
                historical(345, 65, 23, 31.4),
                historical(168, 18, 18, 14.6),
                historical(94, 0, 0, 6.4),
                historical(187, 185, 98, 28.3),
                historical(621, 87, 10, 42.1),
                historical(255, 0, 0, 15.3));
        Project newProject = new Project(185, 150, 45);

        RegressionModel model = RegressionModel.fit(history);
        double[] beta = model.coefficients();
        PredictionInterval interval =
                PredictionInterval.calculate(model, history, newProject, App.tCritical(2, 0.35));

        assertEquals(0.56645, beta[0], 0.00002);
        assertEquals(0.06533, beta[1], 0.00002);
        assertEquals(0.008719, beta[2], 0.00002);
        assertEquals(0.15105, beta[3], 0.00002);
        assertEquals(20.76, model.predict(newProject), 0.02);
        assertEquals(3.495935, interval.standardDeviation(), 0.00001);
        assertEquals(6.131459, interval.range(), 0.00001);
        assertEquals(26.89, interval.upper(), 0.03);
        assertEquals(14.63, interval.lower(), 0.03);
        assertEquals(
                "β0\t0.566457\nβ1\t0.065329\nβ2\t0.008719\nβ3\t0.151049\n"
                        + "Projected Hours\t20.76\nUPI (70%)\t26.89\nLPI (70%)\t14.63\n",
                App.formatRegressionResults(model, newProject, interval));
    }

    @Test
    void reproducesOfficialTable3Results() {
        List<HistoricalProject> history = List.of(
                historical(1142, 1060, 325, 201),
                historical(863, 995, 98, 98),
                historical(1065, 3205, 23, 162),
                historical(554, 120, 0, 54),
                historical(983, 2896, 120, 138),
                historical(256, 485, 88, 61));
        Project newProject = new Project(650, 3000, 155);

        RegressionModel model = RegressionModel.fit(history);
        double[] beta = model.coefficients();
        PredictionInterval interval =
                PredictionInterval.calculate(model, history, newProject, App.tCritical(2, 0.35));

        assertEquals(6.7013, beta[0], 0.001);
        assertEquals(0.0784, beta[1], 0.0002);
        assertEquals(0.0150, beta[2], 0.0002);
        assertEquals(0.2461, beta[3], 0.0002);
        assertEquals(140.9, model.predict(newProject), 0.1);
        assertEquals(22.650775, interval.standardDeviation(), 0.00001);
        assertEquals(38.849706, interval.range(), 0.00001);
        assertEquals(179.7, interval.upper(), 0.2);
        assertEquals(102.1, interval.lower(), 0.2);
    }

    @Test
    void rejectsSingularNormalEquations() {
        List<HistoricalProject> history = List.of(
                historical(1, 1, 1, 2),
                historical(2, 2, 2, 3),
                historical(3, 3, 3, 4),
                historical(4, 4, 4, 5),
                historical(5, 5, 5, 6));

        assertThrows(IllegalArgumentException.class, () -> RegressionModel.fit(history));
    }

    @Test
    void rejectsNegativeNewProjectLoc() {
        assertThrows(IllegalArgumentException.class, () -> new Project(-1, 0, 0));
    }

    @Test
    void rejectsNegativeHistoricalHours() {
        assertThrows(IllegalArgumentException.class,
                () -> historical(1, 2, 3, -1));
    }

    @Test
    void readsHistoricalAndNewProjectDataFromTextFile() throws IOException {
        Path textFile = tempDir.resolve("history.txt");
        Files.writeString(textFile, """
                Added LOC (w),Reused LOC (x),Modified LOC (y),Development Hours
                345,65,23,31.4
                168,18,18,14.6
                94,0,0,6.4
                187,185,98,28.3
                621,87,10,42.1
                255,0,0,15.3
                NEW_PROJECT,185,150,45
                """);

        RegressionInput input = App.readInput(textFile);
        assertEquals(6, input.history().size());
        assertEquals(185, input.newProject().addedLoc(), 0.000001);
    }

    @Test
    void calculatesTheStudentTCriticalValueForThePredictionInterval() {
        assertEquals(1.3862, App.tCritical(2, 0.35), 0.0001);
    }

    @Test
    void integratesTheStudentTDistributionWithSimpsonRule() {
        assertEquals(0.35, new SimpsonIntegration(2).compute(10000, 1.3862), 0.0001);
    }

    @Test
    void computesGammaForIntegerArguments() {
        assertEquals(24.0, new GammaFunction().computeIntGamma(5), 0.00001);
    }

    @Test
    void gaussianEliminationSwapsRowsForTheLargestPivot() {
        double[] solution = GaussianElimination.solve(
                new double[][]{{0, 2}, {1, 1}},
                new double[]{4, 3});

        assertEquals(1.0, solution[0], 0.0000001);
        assertEquals(2.0, solution[1], 0.0000001);
    }

    private static HistoricalProject historical(double added, double reused, double modified, double hours) {
        return new HistoricalProject(new Project(added, reused, modified), hours);
    }
}
