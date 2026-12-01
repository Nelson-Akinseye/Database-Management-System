import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Database {
    private final List<ITable> tables;
    private final List<ISchema> schemas;
    private final String folderName;

    public Database(String folderName, String schemaFileName) {
        this.tables = new ArrayList<>();
        this.schemas = new ArrayList<>();
        this.folderName = folderName;

        IO.readSchema(schemaFileName, folderName, this);
        populateDB();
    }

    public void addTable(ITable table) {
        tables.add(table);
    }

    public void addSchema(ISchema schema) {
        schemas.add(schema);
    }

    public List<ITable> getTables() {
        return tables;
    }

    public List<ISchema> getSchemas() {
        return schemas;
    }

    public void updateTable(ITable table) {
        for (int i = 0; i < tables.size(); i++) {
            if (tables.get(i).getName()
                    .equalsIgnoreCase(table.getName())) {

                tables.set(i, table);
                return;
            }
        }

        tables.add(table);
    }

    public void populateDB() {
        List<ITable> populatedTables = new ArrayList<>();

        for (ITable table : tables) {
            populatedTables.add(IO.readTable(
                    table.getName(),
                    table.getSchema(),
                    folderName));
        }

        tables.clear();
        tables.addAll(populatedTables);
    }

    public void insertData(String query)
            throws InvalidQueryException {

        Pattern pattern = Pattern.compile(
                "(?i)^\\s*insert\\s+into\\s+(\\w+)\\s*"
                        + "\\(([^)]*)\\)\\s*values\\s*"
                        + "\\(([^)]*)\\)\\s*;?\\s*$");

        Matcher matcher = pattern.matcher(query);

        if (!matcher.matches()) {
            throw new InvalidQueryException();
        }

        ITable table = findTable(matcher.group(1));
        List<String> names = IO.parseCsvLine(matcher.group(2));
        List<String> values = IO.parseCsvLine(matcher.group(3));

        if (table == null || names.size() != values.size()) {
            throw new InvalidQueryException();
        }

        ITuple tuple = new Tuple(table.getSchema());

        for (int i = 0;
             i < table.getSchema().getAttributes().size();
             i++) {

            tuple.setValue(i, null);
        }

        for (int i = 0; i < names.size(); i++) {
            int index = attributeIndex(
                    table.getSchema(), names.get(i));

            if (index < 0) {
                throw new InvalidQueryException();
            }

            try {
                tuple.setValue(index, values.get(i));
            } catch (RuntimeException exception) {
                throw new InvalidQueryException();
            }
        }

        table.addTuple(tuple);

        IO.writeTuple(
                table.getName(),
                tuple.getValues(),
                folderName);
    }

    public ITable selectData(String query)
            throws InvalidQueryException {

        Pattern pattern = Pattern.compile(
                "(?i)^\\s*select\\s+(.+?)\\s+from\\s+(\\w+)"
                        + "(?:\\s+where\\s+(.+?))?"
                        + "(?:\\s+order\\s+by\\s+(\\w+))?"
                        + "\\s*;?\\s*$");

        Matcher matcher = pattern.matcher(query);

        if (!matcher.matches()) {
            throw new InvalidQueryException();
        }

        String selection = matcher.group(1).trim();
        ITable source = findTable(matcher.group(2));
        String conditionText = matcher.group(3);
        String orderAttribute = matcher.group(4);

        if (source == null) {
            throw new InvalidQueryException();
        }

        List<Integer> selectedIndexes = new ArrayList<>();

        if (selection.equals("*")) {
            for (int i = 0;
                 i < source.getSchema()
                         .getAttributes().size();
                 i++) {

                selectedIndexes.add(i);
            }
        } else {
            for (String name : selection.split(",")) {
                int index = attributeIndex(
                        source.getSchema(), name.trim());

                if (index < 0) {
                    throw new InvalidQueryException();
                }

                selectedIndexes.add(index);
            }
        }

        Condition condition = conditionText == null
                ? null
                : parseCondition(conditionText);

        Map<Integer, String> resultAttributes =
                new LinkedHashMap<>();

        for (int i = 0; i < selectedIndexes.size(); i++) {
            int sourceIndex = selectedIndexes.get(i);

            resultAttributes.put(
                    i,
                    source.getSchema()
                            .getAttributes()
                            .get(sourceIndex));
        }

        ISchema resultSchema = new Schema(resultAttributes);
        ITable result = new Table("result", resultSchema);

        for (ITuple sourceTuple : source.getTuples()) {
            if (condition == null
                    || matches(sourceTuple,
                    source.getSchema(),
                    condition)) {

                ITuple resultTuple = new Tuple(resultSchema);

                for (int i = 0;
                     i < selectedIndexes.size();
                     i++) {

                    resultTuple.setValue(
                            i,
                            sourceTuple.getValue(
                                    selectedIndexes.get(i)));
                }

                result.addTuple(resultTuple);
            }
        }

        if (orderAttribute != null) {
            int resultIndex =
                    attributeIndex(resultSchema, orderAttribute);

            if (resultIndex < 0) {
                throw new InvalidQueryException();
            }

            final int sortIndex = resultIndex;

            result.getTuples().sort(new Comparator<ITuple>() {
                @Override
                public int compare(ITuple first, ITuple second) {
                    Object a = first.getValue(sortIndex);
                    Object b = second.getValue(sortIndex);

                    return compareObjects(a, b);
                }
            });
        }

        return result;
    }

    public void deleteData(String query)
            throws InvalidQueryException {

        Pattern pattern = Pattern.compile(
                "(?i)^\\s*delete\\s+from\\s+(\\w+)"
                        + "(?:\\s+where\\s+(.+?))?"
                        + "\\s*;?\\s*$");

        Matcher matcher = pattern.matcher(query);

        if (!matcher.matches()) {
            throw new InvalidQueryException();
        }

        ITable table = findTable(matcher.group(1));
        String conditionText = matcher.group(2);

        if (table == null) {
            throw new InvalidQueryException();
        }

        if (conditionText == null) {
            table.getTuples().clear();
        } else {
            Condition condition = parseCondition(conditionText);

            table.getTuples().removeIf(tuple ->
                    matches(tuple, table.getSchema(), condition));
        }

        IO.writeTable(table, folderName);
    }

    private ITable findTable(String tableName) {
        for (ITable table : tables) {
            if (table.getName().equalsIgnoreCase(tableName)) {
                return table;
            }
        }

        return null;
    }

    private int attributeIndex(
            ISchema schema,
            String attributeName) {

        for (int i = 0;
             i < schema.getAttributes().size();
             i++) {

            if (schema.getName(i)
                    .equalsIgnoreCase(attributeName.trim())) {

                return i;
            }
        }

        return -1;
    }

    private Condition parseCondition(String text)
            throws InvalidQueryException {

        Pattern pattern = Pattern.compile(
                "^\\s*(\\w+)\\s*(<=|>=|!=|=|<|>)\\s*(.+?)\\s*$");

        Matcher matcher = pattern.matcher(text);

        if (!matcher.matches()) {
            throw new InvalidQueryException();
        }

        return new Condition(
                matcher.group(1),
                matcher.group(3),
                matcher.group(2));
    }

    private boolean matches(
            ITuple tuple,
            ISchema schema,
            Condition condition) {

        int index = attributeIndex(
                schema, condition.getOperand1());

        if (index < 0) {
            return false;
        }

        Object currentValue = tuple.getValue(index);
        Object expectedValue = convertForComparison(
                condition.getOperand2(),
                schema.getType(index));

        int comparison =
                compareObjects(currentValue, expectedValue);

        switch (condition.getOperator()) {
            case "=":
                return comparison == 0;
            case "!=":
                return comparison != 0;
            case "<":
                return comparison < 0;
            case "<=":
                return comparison <= 0;
            case ">":
                return comparison > 0;
            case ">=":
                return comparison >= 0;
            default:
                return false;
        }
    }

    private Object convertForComparison(
            String value,
            String type) {

        String cleaned = removeQuotes(value.trim());

        switch (type.toLowerCase()) {
            case "integer":
            case "int":
                return Integer.valueOf(cleaned);
            case "double":
                return Double.valueOf(cleaned);
            case "boolean":
                return Boolean.valueOf(cleaned);
            default:
                return cleaned;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compareObjects(
            Object first,
            Object second) {

        if (first == null && second == null) {
            return 0;
        }

        if (first == null) {
            return -1;
        }

        if (second == null) {
            return 1;
        }

        if (first instanceof Comparable
                && first.getClass()
                .isAssignableFrom(second.getClass())) {

            return ((Comparable) first).compareTo(second);
        }

        return first.toString().compareTo(second.toString());
    }

    private String removeQuotes(String text) {
        if (text.length() >= 2
                && ((text.startsWith("\"")
                && text.endsWith("\""))
                || (text.startsWith("'")
                && text.endsWith("'")))) {

            return text.substring(1, text.length() - 1);
        }

        return text;
    }
}