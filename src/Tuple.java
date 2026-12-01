import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Tuple implements ITuple {
    private final Object[] values;
    private final Map<Integer, Class<?>> typeMap;

    public Tuple(ISchema schema) {
        int count = schema.getAttributes().size();

        values = new Object[count];
        typeMap = new HashMap<>();

        for (int i = 0; i < count; i++) {
            String type = schema.getType(i).trim();

            switch (type.toLowerCase()) {
                case "string":
                    typeMap.put(i, String.class);
                    break;
                case "integer":
                case "int":
                    typeMap.put(i, Integer.class);
                    break;
                case "double":
                    typeMap.put(i, Double.class);
                    break;
                case "boolean":
                    typeMap.put(i, Boolean.class);
                    break;
                default:
                    throw new IllegalArgumentException(
                            "Unsupported attribute type: " + type);
            }
        }
    }

    @Override
    public void setValue(int index, Object value) {
        checkIndex(index);
        values[index] = convertValue(index, value);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getValue(int index) {
        checkIndex(index);
        return (T) values[index];
    }

    @Override
    public Object[] getValues() {
        return values.clone();
    }

    @Override
    public void setValues(Object[] newValues) {
        if (newValues == null || newValues.length != values.length) {
            throw new IllegalArgumentException(
                    "Expected " + values.length + " values");
        }

        for (int i = 0; i < newValues.length; i++) {
            setValue(i, newValues[i]);
        }
    }

    private Object convertValue(int index, Object value) {
        if (value == null) {
            return null;
        }

        Class<?> expectedType = typeMap.get(index);

        if (expectedType.isInstance(value)) {
            return value;
        }

        String text = removeQuotes(value.toString().trim());

        if (expectedType == String.class) {
            return text;
        }

        if (expectedType == Integer.class) {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }

            return Integer.valueOf(text);
        }

        if (expectedType == Double.class) {
            if (value instanceof Number) {
                return ((Number) value).doubleValue();
            }

            return Double.valueOf(text);
        }

        if (expectedType == Boolean.class) {
            if (!text.equalsIgnoreCase("true")
                    && !text.equalsIgnoreCase("false")) {
                throw new IllegalArgumentException(
                        "Invalid Boolean value: " + value);
            }

            return Boolean.valueOf(text);
        }

        throw new IllegalArgumentException(
                "Unsupported type at index " + index);
    }

    private String removeQuotes(String text) {
        if (text.length() >= 2) {
            boolean doubleQuoted =
                    text.startsWith("\"") && text.endsWith("\"");
            boolean singleQuoted =
                    text.startsWith("'") && text.endsWith("'");

            if (doubleQuoted || singleQuoted) {
                return text.substring(1, text.length() - 1);
            }
        }

        return text;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= values.length) {
            throw new IndexOutOfBoundsException(
                    "Invalid tuple index: " + index);
        }
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Tuple)) {
            return false;
        }

        Tuple other = (Tuple) object;

        return Arrays.deepEquals(values, other.values)
                && Objects.equals(typeMap, other.typeMap);
    }

    @Override
    public int hashCode() {
        int result = Arrays.deepHashCode(values);
        result = 31 * result + typeMap.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return Arrays.toString(values);
    }
}