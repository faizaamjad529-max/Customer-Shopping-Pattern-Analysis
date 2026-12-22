import java.io.*;
import java.nio.file.*;
import java.util.*;

public class BubbleSortCsv {

    // ---- Change these if you want ----
    static final String INPUT_FILE  = "customer_data.csv";
    static final String OUTPUT_FILE = "sorted_customer_data_bubble.csv";
    static final String SORT_COLUMN = "purchase_amount";
    static final int LIMIT = 100000000;   // test ke liye 10000, full run ke liye 100000000 kar do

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

        int end = Math.min(lines.size(), LIMIT + 1);
        List<String> rows = new ArrayList<>(lines.subList(1, end));
        String[] data = rows.toArray(new String[0]);
        double[] keys = new double[data.length];
        for (int i = 0; i < data.length; i++) {
            keys[i] = Double.parseDouble(data[i].split(",")[col].replace("\"", ""));
        }
        System.out.println("Read " + data.length + " rows. Sorting by " + SORT_COLUMN + "...");

        // 2. Bubble sort (timed)
        long start = System.nanoTime();
        int n = data.length;
        int pass = 0;
        boolean swapped;
        do {
            swapped = false;
            for (int i = 1; i < n; i++) {
                if (keys[i - 1] > keys[i]) {
                    double k = keys[i - 1]; keys[i - 1] = keys[i]; keys[i] = k;
                    String s = data[i - 1]; data[i - 1] = data[i]; data[i] = s;
                    swapped = true;
                }
            }
            n--;
            if (++pass % 5000 == 0)
                System.out.println("Pass " + pass + " done, "
                        + (System.nanoTime() - start) / 1_000_000_000 + " s");
        } while (swapped);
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
        System.out.printf("Sorting took %.3f seconds%n", elapsed / 1e9);
    }
}