import java.io.*;
import java.nio.file.*;
import java.util.*;

public class MergeSortCsv {

    // ---- Change these if you want ----
    static final String INPUT_FILE  = "customer_data.csv";
    static final String OUTPUT_FILE = "sorted_customer_data_merge.csv";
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

        // 2. Merge sort (timed)
        long start = System.nanoTime();
        double[] tmpKeys = new double[keys.length];
        String[] tmpData = new String[data.length];
        mergeSort(keys, data, tmpKeys, tmpData, 0, data.length - 1);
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

    // Splits the range in half, sorts each half, then merges them
    static void mergeSort(double[] keys, String[] data, double[] tmpKeys, String[] tmpData,
                          int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(keys, data, tmpKeys, tmpData, left, mid);
        mergeSort(keys, data, tmpKeys, tmpData, mid + 1, right);
        merge(keys, data, tmpKeys, tmpData, left, mid, right);
    }

    // Merges two sorted halves: [left..mid] and [mid+1..right]
    static void merge(double[] keys, String[] data, double[] tmpKeys, String[] tmpData,
                      int left, int mid, int right) {
        int i = left, j = mid + 1, k = left;

        while (i <= mid && j <= right) {
            if (keys[i] <= keys[j]) {
                tmpKeys[k] = keys[i];
                tmpData[k++] = data[i++];
            } else {
                tmpKeys[k] = keys[j];
                tmpData[k++] = data[j++];
            }
        }
        while (i <= mid) {
            tmpKeys[k] = keys[i];
            tmpData[k++] = data[i++];
        }
        while (j <= right) {
            tmpKeys[k] = keys[j];
            tmpData[k++] = data[j++];
        }

        // copy the merged result back into the original arrays
        for (k = left; k <= right; k++) {
            keys[k] = tmpKeys[k];
            data[k] = tmpData[k];
        }
    }
}