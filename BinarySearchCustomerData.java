import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Scanner;

public class BinarySearchCustomerData {

    public static int binarySearch(ArrayList<Integer> data, int target) {

        int low = 0;
        int high = data.size() - 1;

        while (low <= high) {

            int mid = low + (high - low) / 2;

            if (data.get(mid) == target) {
                return mid;
            }
            else if (data.get(mid) < target) {
                low = mid + 1;
            }
            else {
                high = mid - 1;
            }
        }

        return -1;
    }

    public static String cleanValue(String value) {
        return value.replace("\uFEFF", "")
                    .replace("\"", "")
                    .trim();
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter Purchase Amount to search: ");
        int target = scanner.nextInt();

        ArrayList<Integer> amounts = new ArrayList<>();

        long startTime = System.nanoTime();

        try (BufferedReader br = new BufferedReader(
                new FileReader("sorted_customer_data_bubble.csv"))) {

            String header = br.readLine();

            if (header == null) {
                System.out.println("CSV file is empty.");
                return;
            }

            String[] columns = header.split(",", -1);

            int columnIndex = -1;

            for (int i = 0; i < columns.length; i++) {

                if (cleanValue(columns[i])
                        .equalsIgnoreCase("purchase_amount")) {

                    columnIndex = i;
                    break;
                }
            }

            if (columnIndex == -1) {
                System.out.println("Purchase Amount column not found.");
                return;
            }

            String line;

            while ((line = br.readLine()) != null) {

                String[] values = line.split(",", -1);

                if (values.length > columnIndex) {

                    String value = cleanValue(values[columnIndex]);

                    if (!value.isEmpty()) {
                        amounts.add(Integer.parseInt(value));
                    }
                }
            }

            int result = binarySearch(amounts, target);

            long endTime = System.nanoTime();

            System.out.println("\n===== BINARY SEARCH RESULTS =====");

            if (result != -1) {

                System.out.println("Purchase Amount: " + target);
                System.out.println("Status: Value Found");
                System.out.println("Position: " + (result + 1));

            }
            else {

                System.out.println("Purchase Amount: " + target);
                System.out.println("Status: Value Not Found");
            }

            System.out.println("Total Records: " + amounts.size());

            double timeTaken =
                    (endTime - startTime) / 1_000_000.0;

            System.out.println("Total Time: " + timeTaken + " ms");

        }
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        finally {
            scanner.close();
        }
    }
}