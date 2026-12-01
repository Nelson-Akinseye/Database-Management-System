import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class Schema implements ISchema {
    private final Map<Integer, String> attributes;

    public Schema(Map<Integer, String> attributes) {
        this.attributes = new LinkedHashMap<>(attributes);
    }

    @Override
    public Map<Integer, String> getAttributes() {
        return attributes;
    }

    @Override
    public String getName(int index) {
        String attribute = attributes.get(index);

        if (attribute == null) {
            throw new IndexOutOfBoundsException(
                    "No attribute exists at index " + index);
        }

        int separator = attribute.lastIndexOf(':');

        if (separator < 0) {
            throw new IllegalStateException(
                    "Invalid attribute declaration: " + attribute);
        }

        return attribute.substring(0, separator).trim();
    }

    @Override
    public String getType(int index) {
        String attribute = attributes.get(index);

        if (attribute == null) {
            throw new IndexOutOfBoundsException(
                    "No attribute exists at index " + index);
        }

        int separator = attribute.lastIndexOf(':');

        if (separator < 0) {
            throw new IllegalStateException(
                    "Invalid attribute declaration: " + attribute);
        }

        return attribute.substring(separator + 1).trim();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Schema)) {
            return false;
        }

        Schema other = (Schema) object;
        return Objects.equals(attributes, other.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(attributes);
    }

    @Override
    public String toString() {
        return attributes.toString();
    }
}