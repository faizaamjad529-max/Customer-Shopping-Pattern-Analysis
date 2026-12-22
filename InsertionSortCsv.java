import java.io.*;
import java.nio.file.*;
import java.util.*;

public class InsertionSortCsv {

    // ---- Change these if you want ----
    static final String INPUT_FILE  = "customer_data.csv";
    static final String OUTPUT_FILE = "sorted_customer_data_insertion.csv";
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

        // 2. Insertion sort (timed)
        long start = System.nanoTime();
        int n = data.length;
        for (int i = 1; i < n; i++) {
            double currentKey = keys[i];
            String currentRow = data[i];
            int j = i - 1;

            // shift larger elements one position to the right
            while (j >= 0 && keys[j] > currentKey) {
                keys[j + 1] = keys[j];
                data[j + 1] = data[j];
                j--;
            }
            keys[j + 1] = currentKey;
            data[j + 1] = currentRow;
        }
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