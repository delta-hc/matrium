package com.matrium.app;

import java.util.Locale;

/**
 * Pure Java matrix solver. Every operation produces a {@link Report} containing
 * the formulas, the intermediate steps, and the final result. No Android
 * classes are used here, which also makes the engine easy to test on the JVM.
 */
public final class MatrixEngine {

    private static final double EPS = 1e-9;

    private MatrixEngine() {
    }

    // ---------------------------------------------------------------------
    // Public operations
    // ---------------------------------------------------------------------

    public static Report determinant(double[][] a) {
        Report r = new Report();
        r.title("DETERMINAN · MATRIKS A");
        r.meta("A " + dim(a) + " · operasi det(A)");
        matrix(r, "A", a);

        if (!isSquare(a)) {
            return notSquare(r, "Determinan", a);
        }

        int n = a.length;
        r.blank().section("1 · RUMUS");
        if (n == 1) {
            r.math("det([a]) = a");
            r.note("Matriks 1×1: determinan adalah satu-satunya elemen.");
        } else if (n == 2) {
            r.math("det(A) = ad − bc");
            r.note("a,b adalah baris 1; c,d adalah baris 2.");
        } else if (n == 3) {
            r.math("Aturan Sarrus:");
            r.math("det(A) = aei + bfg + cdh − ceg − bdi − afh");
            r.note("Salin dua kolom pertama ke kanan, lalu jumlahkan diagonal.");
        } else {
            r.math("Ekspansi kofaktor sepanjang baris 1:");
            r.math("det(A) = Σ(j=1..n) (−1)^(1+j) · a1j · det(M1j)");
            r.note("M1j adalah minor: hapus baris 1 dan kolom j.");
        }

        r.blank().section("2 · LANGKAH");
        double det = appendDeterminant(r, a);

        r.blank().section("3 · HASIL");
        r.result("det(A) = " + num(det));
        return r;
    }

    public static Report inverse(double[][] a) {
        Report r = new Report();
        r.title("INVERS · MATRIKS A");
        r.meta("A " + dim(a) + " · operasi A^-1");
        matrix(r, "A", a);

        if (!isSquare(a)) {
            return notSquare(r, "Invers", a);
        }

        int n = a.length;
        double det = detValue(a);

        r.blank().section("1 · RUMUS");
        if (n == 1) {
            r.math("A^-1 = [ 1 / a ]");
        } else if (n == 2) {
            r.math("det(A) = ad − bc");
            r.math("A^-1 = 1/det(A) · [  d  −b ]");
            r.math("                  [ −c   a ]");
        } else {
            r.math("A^-1 = 1/det(A) · adj(A)");
            r.math("adj(A) = Cof(A)^T");
            r.math("Cij = (−1)^(i+j) · det(Mij)");
            r.note("Mij = minor: hapus baris i dan kolom j.");
        }

        r.blank().section("2 · LANGKAH");
        appendDetShort(r, a, det);

        if (Math.abs(det) < EPS) {
            r.blank().section("3 · HASIL");
            r.error("Matriks A singular: det(A) = 0.");
            r.note("Invers tidak ada karena pembagian dengan determinan nol.");
            return r;
        }

        if (n == 1) {
            double[][] inv = {{1.0 / a[0][0]}};
            r.note("Adjoin matriks 1×1 adalah [1].");
            r.blank().section("3 · HASIL");
            matrix(r, "A^-1", inv, Report.Style.RESULT);
            r.blank().section("4 · CEK");
            matrix(r, "A·A^-1", multiply(a, inv));
            r.ok("A·A^-1 = I ✓");
            return r;
        }

        double[][] adj;
        if (n == 2) {
            adj = new double[][]{
                    {a[1][1], -a[0][1]},
                    {-a[1][0], a[0][0]}
            };
            r.math("Adjoin 2×2: tukar diagonal utama, ubah tanda diagonal lain.");
            matrix(r, "adj(A)", adj);
        } else {
            double[][] cof = cofactor(a);
            r.math("Matriks kofaktor Cof(A):");
            matrix(r, "Cof(A)", cof);
            r.math("Adjoin = transpose matriks kofaktor.");
            adj = transpose(cof);
            matrix(r, "adj(A)", adj);
        }

        double[][] inv = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                inv[i][j] = adj[i][j] / det;
            }
        }

        r.blank().section("3 · HASIL");
        matrix(r, "A^-1", inv, Report.Style.RESULT);
        r.note("Setiap elemen adj(A) dibagi det(A) = " + num(det) + ".");

        r.blank().section("4 · CEK");
        double[][] check = multiply(a, inv);
        matrix(r, "A·A^-1", check);
        if (isIdentity(check)) {
            r.ok("A·A^-1 = I ✓");
        } else {
            r.note("Selisih kecil dapat muncul karena pembulatan desimal.");
        }
        return r;
    }

    public static Report addOrSubtract(double[][] a, double[][] b, boolean subtract) {
        Report r = new Report();
        r.title(subtract ? "PENGURANGAN · A − B" : "PENJUMLAHAN · A + B");
        r.meta("A " + dim(a) + " · B " + dim(b));
        matrix(r, "A", a);
        matrix(r, "B", b);

        if (!sameShape(a, b)) {
            r.blank();
            r.error("Ukuran A dan B harus sama.");
            r.note("A " + dim(a) + " sedangkan B " + dim(b) + ".");
            return r;
        }

        int rows = a.length;
        int cols = a[0].length;
        double[][] c = new double[rows][cols];

        r.blank().section("1 · RUMUS");
        r.math(subtract
                ? "(A − B)ij = aij − bij"
                : "(A + B)ij = aij + bij");
        r.note("Operasi dilakukan per elemen pada posisi yang sama.");

        r.blank().section("2 · LANGKAH");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                c[i][j] = subtract ? a[i][j] - b[i][j] : a[i][j] + b[i][j];
                String op = subtract ? " − " : " + ";
                r.math("c" + (i + 1) + (j + 1) + " = "
                        + num(a[i][j]) + op + parenNum(b[i][j])
                        + " = " + num(c[i][j]));
            }
        }

        r.blank().section("3 · HASIL");
        matrix(r, "C", c, Report.Style.RESULT);
        r.note("C juga berukuran " + dim(c) + ".");
        return r;
    }

    public static Report multiplyReport(double[][] a, double[][] b) {
        Report r = new Report();
        r.title("PERKALIAN · A × B");
        r.meta("A " + dim(a) + " · B " + dim(b));
        matrix(r, "A", a);
        matrix(r, "B", b);

        if (a.length == 0 || b.length == 0 || a[0].length != b.length) {
            r.blank();
            r.error("Syarat perkalian tidak terpenuhi: kolom A harus = baris B.");
            r.note("A " + dim(a) + " × B " + dim(b) + " tidak dapat dikalikan.");
            return r;
        }

        int rows = a.length;
        int inner = a[0].length;
        int cols = b[0].length;
        double[][] c = new double[rows][cols];

        r.blank().section("1 · RUMUS");
        r.math("(A·B)ij = Σ(k=1.." + inner + ") aik · bkj");
        r.note("Elemen cij = baris i dari A dikali kolom j dari B.");

        r.blank().section("2 · LANGKAH");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                double sum = 0;
                String lhs = "c" + (i + 1) + (j + 1) + " = ";
                String pad = spaces(lhs.length());

                if (inner == 1) {
                    double product = a[i][0] * b[0][j];
                    c[i][j] = product;
                    r.math(lhs + "(" + num(a[i][0]) + ")(" + num(b[0][j])
                            + ") = " + num(product));
                } else {
                    final int perLine = 3;
                    for (int start = 0; start < inner; start += perLine) {
                        StringBuilder line = new StringBuilder(start == 0 ? lhs : pad + "  ");
                        int end = Math.min(start + perLine, inner);
                        for (int k = start; k < end; k++) {
                            if (k > start) {
                                line.append(" + ");
                            } else if (start > 0) {
                                line.append("+ ");
                            }
                            line.append("(").append(num(a[i][k])).append(")(")
                                    .append(num(b[k][j])).append(")");
                        }
                        r.math(line.toString());
                    }

                    StringBuilder products = new StringBuilder(pad + "= ");
                    for (int k = 0; k < inner; k++) {
                        double product = a[i][k] * b[k][j];
                        sum += product;
                        if (k == 0) {
                            if (product < 0) {
                                products.append("−");
                            }
                            products.append(num(Math.abs(product)));
                        } else {
                            products.append(product < 0 ? " − " : " + ")
                                    .append(num(Math.abs(product)));
                        }
                    }
                    c[i][j] = sum;
                    r.math(products.toString());
                    r.math(pad + "= " + num(sum));
                }
            }
        }

        r.blank().section("3 · HASIL");
        matrix(r, "C", c, Report.Style.RESULT);
        r.note("C berukuran " + rows + "×" + cols + ".");
        return r;
    }

    public static Report transposeReport(double[][] a) {
        Report r = new Report();
        r.title("TRANSPOSE · MATRIKS A");
        r.meta("A " + dim(a) + " · operasi A^T");
        matrix(r, "A", a);

        if (!isRectangular(a)) {
            r.blank().section("HASIL");
            r.error("Bentuk matriks tidak valid.");
            return r;
        }

        int rows = a.length;
        int cols = a[0].length;
        double[][] t = new double[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                t[j][i] = a[i][j];
            }
        }

        r.blank().section("1 · RUMUS");
        r.math("(A^T)ij = aji");
        r.note("Baris ke-i pada A menjadi kolom ke-i pada A^T.");

        r.blank().section("2 · HASIL");
        matrix(r, "A^T", t, Report.Style.RESULT);
        r.note("Ukuran berubah dari " + dim(a) + " menjadi " + dim(t) + ".");
        return r;
    }

    public static Report rank(double[][] a) {
        Report r = new Report();
        r.title("RANK · MATRIKS A");
        r.meta("A " + dim(a) + " · operasi rank(A)");
        matrix(r, "A", a);

        if (!isRectangular(a) || a.length == 0) {
            r.blank().section("HASIL");
            r.error("Bentuk matriks tidak valid.");
            return r;
        }

        int rows = a.length;
        int cols = a[0].length;
        double[][] e = copy(a);

        r.blank().section("1 · RUMUS");
        r.math("rank(A) = banyak baris tak nol pada bentuk eselon baris.");
        r.note("Gunakan operasi baris elementer (OBE):");
        r.math("Ri ↔ Rj   ·   Ri ← Ri + k·Rj");

        r.blank().section("2 · ELIMINASI GAUSS");
        int pivotRow = 0;
        int step = 0;
        boolean changed = false;

        for (int col = 0; col < cols && pivotRow < rows; col++) {
            int best = -1;
            double bestAbs = EPS;
            for (int i = pivotRow; i < rows; i++) {
                double v = Math.abs(e[i][col]);
                if (v > bestAbs) {
                    bestAbs = v;
                    best = i;
                }
            }
            if (best < 0) {
                continue;
            }

            if (best != pivotRow) {
                double[] tmp = e[pivotRow];
                e[pivotRow] = e[best];
                e[best] = tmp;
                step++;
                changed = true;
                r.math("R" + (pivotRow + 1) + " ↔ R" + (best + 1));
                matrix(r, "E" + step, e);
            }

            double pivot = e[pivotRow][col];
            for (int i = pivotRow + 1; i < rows; i++) {
                double factor = e[i][col] / pivot;
                if (Math.abs(factor) < EPS) {
                    e[i][col] = 0;
                    continue;
                }
                for (int j = col; j < cols; j++) {
                    e[i][j] -= factor * e[pivotRow][j];
                }
                e[i][col] = 0;
                cleanRow(e[i]);

                step++;
                changed = true;
                String op;
                if (factor < 0) {
                    op = "R" + (i + 1) + " ← R" + (i + 1) + " + "
                            + num(Math.abs(factor)) + "·R" + (pivotRow + 1);
                } else {
                    op = "R" + (i + 1) + " ← R" + (i + 1) + " − "
                            + num(factor) + "·R" + (pivotRow + 1);
                }
                r.math(op);
                matrix(r, "E" + step, e);
            }
            pivotRow++;
        }

        if (!changed) {
            r.note("Matriks sudah dalam bentuk eselon baris.");
            matrix(r, "E", e);
        }

        int rank = 0;
        for (int i = 0; i < rows; i++) {
            if (!isZeroRow(e[i])) {
                rank++;
            }
        }

        r.blank().section("3 · HASIL");
        r.result("rank(A) = " + rank);
        r.note("nullity(A) = kolom − rank = " + cols + " − " + rank
                + " = " + (cols - rank) + ".");
        return r;
    }

    public static Report trace(double[][] a) {
        Report r = new Report();
        r.title("TRACE · MATRIKS A");
        r.meta("A " + dim(a) + " · operasi tr(A)");
        matrix(r, "A", a);

        if (!isSquare(a)) {
            return notSquare(r, "Trace", a);
        }

        int n = a.length;
        double sum = 0;
        StringBuilder terms = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sum += a[i][i];
            if (i > 0) {
                terms.append(" + ");
            }
            terms.append(parenNum(a[i][i]));
        }

        r.blank().section("1 · RUMUS");
        r.math("tr(A) = a11 + a22 + ... + ann");
        r.note("Trace hanya menjumlahkan elemen diagonal utama.");

        r.blank().section("2 · LANGKAH");
        r.math("tr(A) = " + terms);
        r.math("      = " + num(sum));

        r.blank().section("3 · HASIL");
        r.result("tr(A) = " + num(sum));
        return r;
    }

    // ---------------------------------------------------------------------
    // Determinant helpers
    // ---------------------------------------------------------------------

    private static double appendDeterminant(Report r, double[][] a) {
        int n = a.length;
        if (n == 1) {
            r.math("det(A) = " + num(a[0][0]));
            return a[0][0];
        }
        if (n == 2) {
            return twoByTwo(r, a);
        }
        if (n == 3) {
            return sarrus(r, a);
        }

        double sum = 0;
        double[] terms = new double[n];
        for (int j = 0; j < n; j++) {
            double[][] m = minor(a, 0, j);
            double md = detValue(m);
            double sign = (j % 2 == 0) ? 1 : -1;
            double term = sign * a[0][j] * md;
            terms[j] = term;
            sum += term;

            String signText = (j % 2 == 0) ? "+1" : "−1";
            if (n <= 4) {
                r.math("j=" + (j + 1) + " · minor M1" + (j + 1) + ":");
                matrix(r, "M1" + (j + 1), m);
                r.math("  term = (" + signText + ") · " + num(a[0][j])
                        + " · " + num(md) + " = " + num(term));
            } else {
                r.math("j=" + (j + 1) + " → (" + signText + ") · "
                        + num(a[0][j]) + " · " + num(md)
                        + " = " + num(term));
            }
        }
        r.math("det(A) = " + signedSum(terms));
        r.math("       = " + num(sum));
        return sum;
    }

    private static void appendDetShort(Report r, double[][] a, double det) {
        int n = a.length;
        if (n == 1) {
            r.math("det(A) = " + num(a[0][0]));
        } else if (n == 2) {
            twoByTwo(r, a);
        } else if (n == 3) {
            sarrus(r, a);
        } else {
            r.math("det(A) = " + num(det));
            r.note("Nilai determinan dihitung dengan ekspansi kofaktor.");
        }
    }

    private static double twoByTwo(Report r, double[][] a) {
        double ad = a[0][0] * a[1][1];
        double bc = a[0][1] * a[1][0];
        double det = ad - bc;
        r.math("det(A) = (" + num(a[0][0]) + ")(" + num(a[1][1])
                + ") − (" + num(a[0][1]) + ")(" + num(a[1][0]) + ")");
        r.math("       = " + num(ad) + " − " + parenNum(bc));
        r.math("       = " + num(det));
        return det;
    }

    private static double sarrus(Report r, double[][] a) {
        double t1 = a[0][0] * a[1][1] * a[2][2];
        double t2 = a[0][1] * a[1][2] * a[2][0];
        double t3 = a[0][2] * a[1][0] * a[2][1];
        double t4 = a[0][2] * a[1][1] * a[2][0];
        double t5 = a[0][0] * a[1][2] * a[2][1];
        double t6 = a[0][1] * a[1][0] * a[2][2];
        double det = t1 + t2 + t3 - t4 - t5 - t6;

        r.math("det(A) = " + sarrusSubstitution(a));
        r.math("       = " + signedSum(t1, t2, t3, -t4, -t5, -t6));
        r.math("       = " + num(det));
        return det;
    }

    private static String sarrusSubstitution(double[][] a) {
        StringBuilder sb = new StringBuilder();
        appendProduct(sb, false, a[0][0], a[1][1], a[2][2]);
        appendProduct(sb, false, a[0][1], a[1][2], a[2][0]);
        appendProduct(sb, false, a[0][2], a[1][0], a[2][1]);
        appendProduct(sb, true, a[0][2], a[1][1], a[2][0]);
        appendProduct(sb, true, a[0][0], a[1][2], a[2][1]);
        appendProduct(sb, true, a[0][1], a[1][0], a[2][2]);
        return sb.toString();
    }

    private static void appendProduct(StringBuilder sb, boolean subtract, double... values) {
        if (sb.length() > 0) {
            sb.append(subtract ? " − " : " + ");
        } else if (subtract) {
            sb.append("− ");
        }
        for (double v : values) {
            sb.append("(").append(num(v)).append(")");
        }
    }

    // ---------------------------------------------------------------------
    // Matrix math
    // ---------------------------------------------------------------------

    static double detValue(double[][] a) {
        int n = a.length;
        if (n == 0) {
            return 1;
        }
        if (n == 1) {
            return a[0][0];
        }
        if (n == 2) {
            return a[0][0] * a[1][1] - a[0][1] * a[1][0];
        }
        if (n == 3) {
            return a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1])
                    - a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0])
                    + a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0]);
        }
        double sum = 0;
        for (int j = 0; j < n; j++) {
            double sign = (j % 2 == 0) ? 1 : -1;
            sum += sign * a[0][j] * detValue(minor(a, 0, j));
        }
        return sum;
    }

    static double[][] minor(double[][] a, int skipRow, int skipCol) {
        int n = a.length;
        double[][] m = new double[n - 1][n - 1];
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == skipRow) {
                continue;
            }
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == skipCol) {
                    continue;
                }
                m[r][c++] = a[i][j];
            }
            r++;
        }
        return m;
    }

    static double[][] cofactor(double[][] a) {
        int n = a.length;
        double[][] c = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double sign = ((i + j) % 2 == 0) ? 1 : -1;
                c[i][j] = sign * detValue(minor(a, i, j));
            }
        }
        return c;
    }

    static double[][] transpose(double[][] a) {
        int rows = a.length;
        int cols = a[0].length;
        double[][] t = new double[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                t[j][i] = a[i][j];
            }
        }
        return t;
    }

    static double[][] multiply(double[][] a, double[][] b) {
        int rows = a.length;
        int inner = a[0].length;
        int cols = b[0].length;
        double[][] c = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                double sum = 0;
                for (int k = 0; k < inner; k++) {
                    sum += a[i][k] * b[k][j];
                }
                c[i][j] = sum;
            }
        }
        return c;
    }

    private static boolean isIdentity(double[][] a) {
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                double expected = (i == j) ? 1 : 0;
                if (Math.abs(a[i][j] - expected) > 1e-6) {
                    return false;
                }
            }
        }
        return true;
    }

    static boolean isSquare(double[][] a) {
        if (!isRectangular(a)) {
            return false;
        }
        return a.length == a[0].length;
    }

    static boolean isRectangular(double[][] a) {
        if (a == null || a.length == 0 || a[0] == null) {
            return false;
        }
        int cols = a[0].length;
        if (cols == 0) {
            return false;
        }
        for (double[] row : a) {
            if (row == null || row.length != cols) {
                return false;
            }
        }
        return true;
    }

    private static boolean sameShape(double[][] a, double[][] b) {
        return isRectangular(a) && isRectangular(b)
                && a.length == b.length && a[0].length == b[0].length;
    }

    private static double[][] copy(double[][] a) {
        double[][] c = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            c[i] = a[i].clone();
        }
        return c;
    }

    private static void cleanRow(double[] row) {
        for (int i = 0; i < row.length; i++) {
            if (Math.abs(row[i]) < EPS) {
                row[i] = 0;
            }
        }
    }

    private static boolean isZeroRow(double[] row) {
        for (double v : row) {
            if (Math.abs(v) > EPS) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------------
    // Formatting
    // ---------------------------------------------------------------------

    static String dim(double[][] a) {
        if (a == null || a.length == 0 || a[0] == null) {
            return "0×0";
        }
        return a.length + "×" + a[0].length;
    }

    static String num(double v) {
        return format(v).replace('-', '−');
    }

    private static String parenNum(double v) {
        return v < 0 ? "(" + num(v) + ")" : num(v);
    }

    private static String format(double v) {
        if (Math.abs(v) < 5e-10) {
            v = 0;
        }
        if (v == Math.rint(v) && Math.abs(v) < 1_000_000_000_000L) {
            return Long.toString((long) v);
        }
        String s = String.format(Locale.US, "%.4f", v);
        while (s.endsWith("0")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    static void matrix(Report r, String label, double[][] m) {
        matrix(r, label, m, Report.Style.MATH);
    }

    static void matrix(Report r, String label, double[][] m, Report.Style style) {
        if (m == null || m.length == 0 || m[0] == null) {
            return;
        }
        int rows = m.length;
        int cols = m[0].length;
        String[][] cells = new String[rows][cols];
        int[] width = new int[cols];
        for (int j = 0; j < cols; j++) {
            width[j] = 1;
            for (int i = 0; i < rows; i++) {
                cells[i][j] = num(m[i][j]);
                width[j] = Math.max(width[j], cells[i][j].length());
            }
        }

        String head = label == null || label.isEmpty() ? "" : label + " = ";
        String pad = spaces(head.length());
        for (int i = 0; i < rows; i++) {
            StringBuilder line = new StringBuilder(i == 0 ? head : pad);
            line.append("[ ");
            for (int j = 0; j < cols; j++) {
                if (j > 0) {
                    line.append("  ");
                }
                int padCount = width[j] - cells[i][j].length();
                line.append(spaces(padCount)).append(cells[i][j]);
            }
            line.append(" ]");
            r.add(style, line.toString());
        }
    }

    private static String signedSum(double... values) {
        StringBuilder sb = new StringBuilder();
        for (double v : values) {
            if (sb.length() == 0) {
                if (v < 0) {
                    sb.append("−");
                }
            } else {
                sb.append(v < 0 ? " − " : " + ");
            }
            sb.append(num(Math.abs(v)));
        }
        return sb.toString();
    }

    private static String spaces(int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static Report notSquare(Report r, String operation, double[][] a) {
        r.blank().section("HASIL");
        r.error(operation + " hanya untuk matriks persegi (baris = kolom).");
        r.note("Ukuran A sekarang " + dim(a) + ".");
        return r;
    }
}
