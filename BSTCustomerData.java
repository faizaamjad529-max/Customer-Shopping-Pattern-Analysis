import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Scanner;

public class BSTCustomerData {

    // BST Node
    static class Node {

        int data;
        int count;
        Node left;
        Node right;

        Node(int data, int count) {
            this.data = data;
            this.count = count;
            this.left = null;
            this.right = null;
        }
    }

    // Remove quotation marks and spaces
    public static String cleanValue(String value) {

        return value.replace("\uFEFF", "")
                    .replace("\"", "")
                    .trim();
    }

    // Build a balanced BST from sorted data
    public static Node buildBST(
            ArrayList<Integer> values,
            int low,
            int high) {

        if (low > high) {
            return null;
        }

        int mid = low + (high - low) / 2;

        int value = values.get(mid);

        // Move to the first occurrence of this value
        while (mid > low && values.get(mid - 1) == value) {
            mid--;
        }

        int count = 0;

        while (mid + count <= high &&
               values.get(mid + count) == value) {
            count++;
        }

        Node root = new Node(value, count);

        root.left = buildBST(values, low, mid - 1);

        root.right = buildBST(
                values, mid + count, high
        );

        return root;
    }

    // BST Search
    public static Node searchBST(Node root, int target) {

        while (root != null) {

            if (target == root.data) {
                return root;
            }

            else if (target < root.data) {
                root = root.left;
            }

            else {
                root = root.right;
            }
        }

        return null;
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter Purchase Amount to search: ");

        int target = scanner.nextInt();

        ArrayList<Integer> amounts = new ArrayList<>();

        long startTime = System.nanoTime();

        try (BufferedReader br = new BufferedReader(
                new FileReader("sorted_customer_data_bubble.csv"))) {

            // Read CSV header
            String header = br.readLine();

            if (header == null) {
                System.out.println("CSV file is empty.");
                return;
            }

            String[] columns = header.split(",", -1);

            int columnIndex = -1;

            // Find purchase_amount column
            for (int i = 0; i < columns.length; i++) {

                if (cleanValue(columns[i])
                        .equalsIgnoreCase("purchase_amount")) {

                    columnIndex = i;
                    break;
                }
            }

            if (columnIndex == -1) {
                System.out.println(
                    "Purchase Amount column not found."
                );
                return;
            }

            // Read purchase amounts
            String line;

            while ((line = br.readLine()) != null) {

                String[] values = line.split(",", -1);

                if (values.length > columnIndex) {

                    String value = cleanValue(
                            values[columnIndex]
                    );

                    if (!value.isEmpty()) {
                        amounts.add(Integer.parseInt(value));
                    }
                }
            }

            // Build Binary Search Tree
            Node root = buildBST(
                    amounts, 0, amounts.size() - 1
            );

            // Search for target value
            Node result = searchBST(root, target);

            long endTime = System.nanoTime();

            // Display results
            System.out.println("\n===== BST SEARCH RESULTS =====");

            if (result != null) {

                System.out.println(
                    "Purchase Amount: " + target
                );

                System.out.println("Status: Value Found");

                System.out.println(
                    "Occurrences: " + result.count
                );

            } else {

                System.out.println(
                    "Purchase Amount: " + target
                );

                System.out.println("Status: Value Not Found");
            }

            System.out.println(
                "Total Records: " + amounts.size()
            );

            double timeTaken =
                    (endTime - startTime) / 1_000_000.0;

            System.out.println(
                "Total Time: " + timeTaken + " ms"
            );

        }

        catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

        }

        finally {
            scanner.close();
        }
    }
}