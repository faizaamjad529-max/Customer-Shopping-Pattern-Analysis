import java.io.*;
import java.nio.file.*;
import java.util.*;

public class HeapSortCsv {

    // ---- Change these if you want ----
    static final String INPUT_FILE  = "customer_data.csv";
    static final String OUTPUT_FILE = "sorted_customer_data_heap.csv";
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

        // 2. Heap sort (timed)
        long start = System.nanoTime();
        heapSort(keys, data);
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

    static void heapSort(double[] keys, String[] data) {
        int n = keys.length;

        // Step 1: build a max-heap (largest value at index 0)
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDown(keys, data, i, n);
        }

        // Step 2: repeatedly move the largest value to the end and shrink the heap
        for (int end = n - 1; end > 0; end--) {
            swap(keys, data, 0, end);
            siftDown(keys, data, 0, end);
        }
    }

    // Pushes the value at index i down until the max-heap rule holds again
    static void siftDown(double[] keys, String[] data, int i, int size) {
        while (true) {
            int left = 2 * i + 1;
            int right = left + 1;
            int largest = i;

            if (left < size && keys[left] > keys[largest]) largest = left;
            if (right < size && keys[right] > keys[largest]) largest = right;

            if (largest == i) return;

            swap(keys, data, i, largest);
            i = largest;
        }
    }

    static void swap(double[] keys, String[] data, int a, int b) {
        double k = keys[a]; keys[a] = keys[b]; keys[b] = k;
        String s = data[a]; data[a] = data[b]; data[b] = s;
    }
}