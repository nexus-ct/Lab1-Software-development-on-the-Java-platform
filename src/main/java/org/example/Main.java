import java.util.Random;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Персональні дані студента
        int recordBookNumber = 3620;
        String firstName = "Богдан";
        String lastName = "Шостак";
        String group = "ІО-36";


        // Вивід початкової інформації
        int C5 = Math.floorMod(recordBookNumber, 5);
        int C7 = Math.floorMod(recordBookNumber, 7);
        int C11 = Math.floorMod(recordBookNumber, 11);
        System.out.printf("Залікова книжка=%d  C5=%d  C7=%d  C11=%d%n", recordBookNumber, C5, C7, C11);
        System.out.printf("Прізвище: %s   Ім'я: %s   Група: %s%n", lastName, firstName, group);

        System.out.print("\nВведіть константу a (int, множник для C = a * B): ");
        int a = safeNextInt(sc, 3);

        System.out.println("\nВиберіть режим створення матриці B:");
        System.out.println("1 - Статична");
        System.out.println("2 - Випадкова");
        System.out.print("Ваш вибір (1/2): ");
        int choice = safeNextInt(sc, 1);

        int[][] B_as_int;
        if (choice == 2) {
            System.out.print("Кількість рядків: ");
            int rows = safeNextInt(sc, 3);
            System.out.print("Кількість стовпців: ");
            int cols = safeNextInt(sc, 3);

            System.out.print("Мінімальне значення (ціле, >= -128): ");
            int min = safeNextInt(sc, -50);
            System.out.print("Максимальне значення (ціле, <= 127): ");
            int max = safeNextInt(sc, 50);

            if (min < Byte.MIN_VALUE) min = Byte.MIN_VALUE;
            if (max > Byte.MAX_VALUE) max = Byte.MAX_VALUE;
            if (min > max) { int t = min; min = max; max = t; }

            System.out.print("Введіть seed-число для генератора або натисніть Enter: ");
            String seedLine = sc.nextLine();
            long seed = System.currentTimeMillis();
            if (!seedLine.isBlank()) {
                try { seed = Long.parseLong(seedLine.trim()); } catch (NumberFormatException ignored) {}
            }

            B_as_int = generateRandomMatrix(rows, cols, min, max, seed);
        } else {
            B_as_int = new int[][] {
                    {10, -20, 30},
                    {5, 127, -40},
                    {-1, 2, 3}
            };
            System.out.println("Використовується статична матриця B");
        }

        System.out.println();
        System.out.println("Тип елементів матриці: byte");

        try {
            byte[][] B = toByteMatrix(B_as_int);
            System.out.println("\nМатриця B:");
            printMatrix(B);

            // C = a * B
            byte[][] C = multiplyMatrixByScalar(B, a);
            System.out.println("\nРезультат (матриця C = a * B):");
            printMatrix(C);

            // Сума найменших елементів кожного рядка матриці C
            int[] rowMins = rowMinima(C);
            int sumOfRowMins = 0;
            System.out.print("Мінімум кожного рядка: ");
            for (int i = 0; i < rowMins.length; i++) {
                System.out.print(rowMins[i] + (i < rowMins.length - 1 ? ", " : ""));
                sumOfRowMins += rowMins[i];
            }
            System.out.printf("%nСума мінімумів по рядках: %d%n", sumOfRowMins);

        } catch (IllegalArgumentException | ArithmeticException ex) {
            System.err.println("Помилка під час виконання: " + ex.getMessage());
        } catch (Exception ex) {
            System.err.println("Непередбачена помилка: " + ex.toString());
        } finally {
            sc.close();
        }
    }
    
    private static int safeNextInt(Scanner sc, int defaultVal) {
        String line = sc.nextLine();
        if (line.isBlank()) return defaultVal;
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static int[][] generateRandomMatrix(int rows, int cols, int min, int max, long seed) {
        Random rnd = new Random(seed);
        int[][] m = new int[rows][cols];
        int range = max - min + 1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m[i][j] = min + rnd.nextInt(range);
            }
        }
        return m;
    }

    private static byte[][] toByteMatrix(int[][] src) {
        if (src == null || src.length == 0) throw new IllegalArgumentException("Вхідна матриця порожня або null");
        int rows = src.length;
        int cols = src[0].length;
        for (int i = 1; i < rows; i++) if (src[i].length != cols) throw new IllegalArgumentException("Матриця має бути прямокутною");
        byte[][] result = new byte[rows][cols];
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
            int v = src[i][j];
            if (v < Byte.MIN_VALUE || v > Byte.MAX_VALUE) {
                throw new IllegalArgumentException(String.format("Елемент [%d][%d]=%d поза межами byte", i, j, v));
            }
            result[i][j] = (byte) v;
        }
        return result;
    }

    private static byte[][] multiplyMatrixByScalar(byte[][] m, int a) {
        if (m == null || m.length == 0) throw new IllegalArgumentException("Матриця для множення порожня або null");
        int rows = m.length;
        int cols = m[0].length;
        byte[][] res = new byte[rows][cols];
        for (int i = 0; i < rows; i++) {
            if (m[i].length != cols) throw new IllegalArgumentException("Матриця має бути прямокутною");
            for (int j = 0; j < cols; j++) {
                int prod = m[i][j] * a;
                if (prod < Byte.MIN_VALUE || prod > Byte.MAX_VALUE) {
                    throw new ArithmeticException(String.format(
                            "Переповнення: m[%d][%d]=%d * %d = %d (поза byte)", i, j, m[i][j], a, prod));
                }
                res[i][j] = (byte) prod;
            }
        }
        return res;
    }

    private static int[] rowMinima(byte[][] m) {
        if (m == null || m.length == 0) throw new IllegalArgumentException("Матриця порожня або null при пошуку мінімумів");
        int rows = m.length;
        int cols = m[0].length;
        int[] mins = new int[rows];
        for (int i = 0; i < rows; i++) {
            if (m[i].length != cols) throw new IllegalArgumentException("Матриця має бути прямокутною");
            int min = Byte.MAX_VALUE;
            for (int j = 0; j < cols; j++) if (m[i][j] < min) min = m[i][j];
            mins[i] = min;
        }
        return mins;
    }

    private static void printMatrix(byte[][] m) {
        for (byte[] row : m) {
            System.out.print("|");
            for (byte v : row) System.out.printf("%4d ", v);
            System.out.println("|");
        }
    }
}