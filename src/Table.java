import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Table implements ITable {
    private final String name;
    private final List<ITuple> tuples;
    private final ISchema schema;

    public Table(String name, ISchema schema) {
        this.name = name;
        this.schema = schema;
        this.tuples = new ArrayList<>();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void addTuple(ITuple tuple) {
        if (tuple == null) {
            throw new IllegalArgumentException("Tuple cannot be null");
        }

        tuples.add(tuple);
    }

    @Override
    public List<ITuple> getTuples() {
        return tuples;
    }

    @Override
    public ISchema getSchema() {
        return schema;
    }

    @Override
    public String toString() {
        return "Table{name='" + name
                + "', schema=" + schema
                + ", tuples=" + tuples + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Table)) {
            return false;
        }

        Table other = (Table) object;

        Set<ITuple> thisTuples = new HashSet<>(tuples);
        Set<ITuple> otherTuples = new HashSet<>(other.tuples);

        return Objects.equals(schema, other.schema)
                && thisTuples.equals(otherTuples);
    }

    @Override
    public int hashCode() {
        return Objects.hash(schema, new HashSet<>(tuples));
    }
}