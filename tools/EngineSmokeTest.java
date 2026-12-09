package com.matrium.app;

import java.util.Random;

/**
 * JVM-only checks for the matrix engine. Run with tools/test-engine.sh.
 */
public final class EngineSmokeTest {

    private static int checks = 0;

    public static void main(String[] args) {
        check("det 1x1", MatrixEngine.detValue(new double[][]{{7}}), 7);
        check("det 2x2", MatrixEngine.detValue(new double[][]{{1, 2}, {3, 4}}), -2);
        check("det 3x3", MatrixEngine.detValue(new double[][]{
                {6, 1, 1}, {4, -2, 5}, {2, 8, 7}}), -306);
        check("det example", MatrixEngine.detValue(new double[][]{
                {2, -1, 3}, {0, 4, 1}, {5, 2, -2}}), -85);

        double[][] product = MatrixEngine.multiply(
                new double[][]{{1, 2, 3}, {4, 5, 6}},
                new double[][]{{7, 8}, {9, 10}, {11, 12}});
        check("multiply c11", product[0][0], 58);
        check("multiply c12", product[0][1], 64);
        check("multiply c22", product[1][1], 154);

        Random random = new Random(42);
        for (int n = 1; n <= 6; n++) {
            for (int trial = 0; trial < 12; trial++) {
                double[][] a = randomMatrix(random, n, n);
                double expected = permutationDet(a);
                double actual = MatrixEngine.detValue(a);
                if (Math.abs(actual - expected) > 1e-8) {
                    throw new AssertionError("detValue n=" + n + " expected "
                            + expected + " got " + actual);
                }
                checks++;

                if (Math.abs(actual) > 1e-3) {
                    double[][] cof = MatrixEngine.cofactor(a);
                    double[][] adj = MatrixEngine.transpose(cof);
                    double[][] inv = new double[n][n];
                    for (int i = 0; i < n; i++) {
                        for (int j = 0; j < n; j++) {
                            inv[i][j] = adj[i][j] / actual;
                        }
                    }
                    double[][] identity = MatrixEngine.multiply(a, inv);
                    assertIdentity(identity, n);
                    checks++;
                }
            }
        }

        checkReportContains("singular inverse", MatrixEngine.inverse(new double[][]{
                {1, 2}, {2, 4}}), "singular");
        checkReportContains("non square det", MatrixEngine.determinant(new double[][]{
                {1, 2, 3}, {4, 5, 6}}), "persegi");
        checkReportContains("bad multiply", MatrixEngine.multiplyReport(
                new double[][]{{1, 2}}, new double[][]{{1, 2}}), "tidak dapat dikalikan");
        checkReportContains("rank zero", MatrixEngine.rank(new double[][]{
                {0, 0, 0}, {0, 0, 0}}), "rank(A) = 0");
        checkReportContains("rank 2", MatrixEngine.rank(new double[][]{
                {1, 2, 3}, {2, 4, 6}, {1, 1, 1}}), "rank(A) = 2");
        checkReportContains("add mismatch", MatrixEngine.addOrSubtract(
                new double[][]{{1, 2}}, new double[][]{{1}, {2}}, false), "harus sama");
        checkReportContains("trace", MatrixEngine.trace(new double[][]{
                {2, 9}, {9, -5}}), "tr(A) = \u22123");

        checkReportContains("example inverse", MatrixEngine.inverse(new double[][]{
                {2, -1, 3}, {0, 4, 1}, {5, 2, -2}}), "A·A^-1 = I");
        checkReportContains("4x4 inverse", MatrixEngine.inverse(new double[][]{
                {4, 7, 2, 1}, {3, 6, 1, 0}, {2, 5, 3, 1}, {1, 2, 1, 4}}), "A·A^-1 = I");
        checkReportContains("6x6 inverse", MatrixEngine.inverse(example6()), "A·A^-1 = I");

        print(MatrixEngine.determinant(new double[][]{
                {4, 7, 2, 1}, {3, 6, 1, 0}, {2, 5, 3, 1}, {1, 2, 1, 4}}));

        System.out.println("ALL CHECKS PASSED: " + checks);
    }

    private static double[][] example6() {
        return new double[][]{
                {2, 1, 0, 3, 1, 2},
                {1, 3, 2, 0, 1, 0},
                {0, 2, 4, 1, 3, 1},
                {3, 0, 1, 5, 2, 2},
                {1, 2, 3, 0, 4, 1},
                {2, 0, 1, 2, 1, 3}
        };
    }

    private static double[][] randomMatrix(Random random, int rows, int cols) {
        double[][] a = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                a[i][j] = random.nextInt(9) - 4;
            }
        }
        return a;
    }

    private static double permutationDet(double[][] a) {
        int n = a.length;
        int[] perm = new int[n];
        boolean[] used = new boolean[n];
        return permute(a, perm, used, 0);
    }

    private static double permute(double[][] a, int[] perm, boolean[] used, int depth) {
        int n = a.length;
        if (depth == n) {
            int inversions = 0;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (perm[i] > perm[j]) {
                        inversions++;
                    }
                }
            }
            double value = (inversions % 2 == 0) ? 1 : -1;
            for (int i = 0; i < n; i++) {
                value *= a[i][perm[i]];
            }
            return value;
        }
        double sum = 0;
        for (int col = 0; col < n; col++) {
            if (used[col]) {
                continue;
            }
            used[col] = true;
            perm[depth] = col;
            sum += permute(a, perm, used, depth + 1);
            used[col] = false;
        }
        return sum;
    }

    private static void assertIdentity(double[][] a, int n) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double expected = (i == j) ? 1 : 0;
                if (Math.abs(a[i][j] - expected) > 1e-7) {
                    throw new AssertionError("inverse check failed at " + i + "," + j
                            + ": " + a[i][j]);
                }
            }
        }
    }

    private static void check(String label, double actual, double expected) {
        if (Math.abs(actual - expected) > 1e-8) {
            throw new AssertionError(label + ": expected " + expected + " but got " + actual);
        }
        checks++;
    }

    private static void checkReportContains(String label, Report report, String needle) {
        StringBuilder text = new StringBuilder();
        for (Report.Line line : report.lines()) {
            text.append(line.text()).append('\n');
        }
        if (!text.toString().contains(needle)) {
            throw new AssertionError(label + ": report does not contain \"" + needle
                    + "\"\n" + text);
        }
        checks++;
    }

    private static void print(Report report) {
        for (Report.Line line : report.lines()) {
            System.out.println("[" + line.style() + "] " + line.text());
        }
        System.out.println();
    }
}
