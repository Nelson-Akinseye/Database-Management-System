import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class IO {

    public static ITable readTable(
            String tableName,
            ISchema schema,
            String folder) {

        Table table = new Table(tableName, schema);
        Path file = tablePath(tableName, folder);

        if (!Files.exists(file)) {
            return table;
        }

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);

                if (fields.size() != schema.getAttributes().size()) {
                    throw new IllegalArgumentException(
                            "Incorrect number of values in " + file
                                    + ": " + line);
                }

                Tuple tuple = new Tuple(schema);
                tuple.setValues(fields.toArray(new Object[0]));
                table.addTuple(tuple);
            }
        } catch (IOException exception) {
            throw new RuntimeException(
                    "Could not read table " + tableName, exception);
        }

        return table;
    }

    public static void writeTable(ITable table, String folder) {
        Path file = tablePath(table.getName(), folder);
        createFolder(file.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            for (ITuple tuple : table.getTuples()) {
                writer.write(toCsv(tuple.getValues()));
                writer.newLine();
            }
        } catch (IOException exception) {
            throw new RuntimeException(
                    "Could not write table " + table.getName(), exception);
        }
    }

    public static void printTable(ITable table, ISchema schema) {
        int count = schema.getAttributes().size();

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                System.out.print("\t");
            }

            System.out.print(schema.getName(i));
        }

        System.out.println();

        for (ITuple tuple : table.getTuples()) {
            Object[] values = tuple.getValues();

            for (int i = 0; i < values.length; i++) {
                if (i > 0) {
                    System.out.print("\t");
                }

                System.out.print(values[i]);
            }

            System.out.println();
        }
    }

    public static void writeTuple(
            String tableName,
            Object[] values,
            String folder) {

        Path file = tablePath(tableName, folder);
        createFolder(file.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(toCsv(values));
            writer.newLine();
        } catch (IOException exception) {
            throw new RuntimeException(
                    "Could not append to table " + tableName, exception);
        }
    }

    public static void readSchema(
            String schemaFileName,
            String folderName,
            Database database) {

        Path schemaPath = Paths.get(schemaFileName);

        if (!schemaPath.isAbsolute()) {
            schemaPath = Paths.get(folderName, schemaFileName);
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(schemaPath)) {

            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] pieces = line.split("\\s*,\\s*");

                if (pieces.length < 2) {
                    pieces = line.split("\\s+");
                }

                if (pieces.length < 2) {
                    throw new IllegalArgumentException(
                            "Invalid schema line: " + line);
                }

                String tableName = pieces[0].trim();
                Map<Integer, String> attributes =
                        new LinkedHashMap<>();

                for (int i = 1; i < pieces.length; i++) {
                    String declaration = pieces[i].trim();

                    if (!declaration.contains(":")) {
                        throw new IllegalArgumentException(
                                "Invalid attribute: " + declaration);
                    }

                    attributes.put(i - 1, declaration);
                }

                ISchema schema = new Schema(attributes);

                database.addSchema(schema);
                database.addTable(new Table(tableName, schema));
            }
        } catch (IOException exception) {
            throw new RuntimeException(
                    "Could not read schema file " + schemaPath,
                    exception);
        }
    }

    static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        char quoteCharacter = '\0';

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);

            if ((character == '"' || character == '\'')
                    && (!quoted || character == quoteCharacter)) {
                if (!quoted) {
                    quoted = true;
                    quoteCharacter = character;
                } else {
                    quoted = false;
                }
            } else if (character == ',' && !quoted) {
                result.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }

        result.add(current.toString().trim());
        return result;
    }

    private static String toCsv(Object[] values) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                result.append(',');
            }

            String text = values[i] == null
                    ? ""
                    : values[i].toString();

            if (text.contains(",")
                    || text.contains("\"")
                    || text.contains("\n")) {

                text = "\"" + text.replace("\"", "\"\"") + "\"";
            }

            result.append(text);
        }

        return result.toString();
    }

    private static Path tablePath(
            String tableName,
            String folder) {

        return Paths.get(folder, tableName + ".csv");
    }

    private static void createFolder(Path folder) {
        if (folder == null) {
            return;
        }

        try {
            Files.createDirectories(folder);
        } catch (IOException exception) {
            throw new RuntimeException(
                    "Could not create folder " + folder, exception);
        }
    }
}