import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        String folderName =
                args.length > 0 ? args[0] : ".";

        String schemaFileName =
                args.length > 1 ? args[1] : "schema.txt";

        Database database;

        try {
            database = new Database(
                    folderName,
                    schemaFileName);
        } catch (RuntimeException exception) {
            System.err.println(
                    "Could not start database: "
                            + exception.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("db> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String query = scanner.nextLine().trim();

            if (query.equalsIgnoreCase("exit")) {
                break;
            }

            if (!query.isEmpty()) {
                runQuery(query, database);
            }
        }

        scanner.close();
    }

    public static void runQuery(
            String query,
            Database database) {

        String normalized = query.trim().toLowerCase();

        try {
            if (normalized.startsWith("select ")) {
                ITable result = database.selectData(query);
                IO.printTable(result, result.getSchema());

            } else if (normalized.startsWith("insert ")) {
                database.insertData(query);
                System.out.println("Tuple inserted.");

            } else if (normalized.startsWith("delete ")) {
                database.deleteData(query);
                System.out.println("Tuple(s) deleted.");

            } else {
                throw new InvalidQueryException();
            }
        } catch (InvalidQueryException exception) {
            System.err.println("Invalid query.");
        } catch (RuntimeException exception) {
            System.err.println(
                    "Query failed: " + exception.getMessage());
        }
    }
}