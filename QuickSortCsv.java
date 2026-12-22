import java.io.*;
import java.nio.file.*;
import java.util.*;

public class QuickSortCsv {

    // ---- Change these if you want ----
    static final String INPUT_FILE  = "customer_data.csv";
    static final String OUTPUT_FILE = "sorted_customer_data_quick.csv";
    static final String SORT_COLUMN = "purchase_amount";   // any numeric column, e.g. age, income

    public static void main(String[] args) throws IOException {
        // 1. Read the file
        List<String> lines = Files.readAllLines(Paths.get(INPUT_FILE));
        String header = lines.get(0);
        String[] columns = header.replace("\"", "").split(",");
        int col = Arrays.asList(columns).indexOf(SORT_COLUMN);
        if (col < 0) {
            System.out.println("Column not found: " + SORT_COLUMN);
            return;
        }

        String[] data = lines.subList(1, lines.size()).toArray(new String[0]);
        double[] keys = new double[data.length];
        for (int i = 0; i < data.length; i++) {
            keys[i] = Double.parseDouble(data[i].split(",")[col].replace("\"", ""));
        }
        System.out.println("Read " + data.length + " rows. Sorting by " + SORT_COLUMN + "...");

        // 2. Quick sort (timed)
        long start = System.nanoTime();
        quickSort(keys, data, 0, data.length - 1);
        long elapsed = System.nanoTime() - start;

        // 3. Save the sorted data
        try (BufferedWriter out = Files.newBufferedWriter(Paths.get(OUTPUT_FILE))) {
            out.write(header);
            out.newLine();
            for (String row : data) {
                out.write(row);
                out.newLine();
            }
        }
        System.out.println("Saved to " + OUTPUT_FILE);

        // 4. Show the time
        System.out.printf("Sorting took %.3f seconds (%d ms)%n", elapsed / 1e9, elapsed / 1_000_000);
    }

    // Picks a pivot, moves smaller values to its left and larger to its right,
    // then sorts each side. Recurses on the smaller side and loops on the larger
    // side so the recursion depth stays small.
    static void quickSort(double[] keys, String[] data, int low, int high) {
        while (low < high) {
            double pivot = keys[(low + high) >>> 1];   // middle element as pivot
            int i = low, j = high;

            while (i <= j) {
                while (keys[i] < pivot) i++;
                while (keys[j] > pivot) j--;
                if (i <= j) {
                    double k = keys[i]; keys[i] = keys[j]; keys[j] = k;
                    String s = data[i]; data[i] = data[j]; data[j] = s;
                    i++;
                    j--;
                }
            }

            // now [low..j] <= pivot and [i..high] >= pivot
            if (j - low < high - i) {
                quickSort(keys, data, low, j);
                low = i;
            } else {
                quickSort(keys, data, i, high);
                high = j;
            }
        }
    }
}